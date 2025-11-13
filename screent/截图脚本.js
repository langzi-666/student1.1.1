const puppeteer = require("puppeteer");
const fs = require("fs");
const path = require("path");

// 配置
const FRONTEND_URL = "http://localhost:5173";
const API_URL = "http://localhost:3000/api";
const SCREENSHOT_DIR = path.join(__dirname, "pages");
const DELAY = 2000; // 页面加载等待时间（毫秒）

// 等待函数（替代已废弃的 page.waitForTimeout）
function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

// 测试账号（根据README中的种子数据）
const TEST_ACCOUNTS = {
  admin: {
    email: "admin@petadoption.com",
    password: "admin123",
  },
  volunteer: {
    email: "volunteer1@petadoption.com",
    password: "volunteer123",
  },
  user: {
    email: "user1@example.com",
    password: "user123",
  },
};

// 确保截图目录存在
if (!fs.existsSync(SCREENSHOT_DIR)) {
  fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });
}

// 清除登录状态
async function clearAuth(page) {
  await page.evaluate(() => {
    localStorage.removeItem("token");
    localStorage.removeItem("auth-storage");
  });
  await wait(500);
}

// 登录函数
async function login(page, email, password) {
  try {
    console.log(`正在登录: ${email}`);
    await page.goto(`${FRONTEND_URL}/login`, { waitUntil: "networkidle2" });
    await wait(DELAY);

    // 等待表单加载
    await page.waitForSelector("form, .ant-form", { timeout: 10000 });
    await wait(1000);

    // 使用 Puppeteer API 填写表单（更可靠）
    try {
      // 查找邮箱输入框（尝试多种选择器）
      const emailSelectors = [
        'input[type="text"]',
        'input[placeholder*="邮箱"]',
        'input[placeholder*="手机"]',
        'input[id*="email"]',
        'input[name*="email"]',
        ".ant-input",
      ];

      let emailInput = null;
      for (const selector of emailSelectors) {
        const inputs = await page.$$(selector);
        for (const input of inputs) {
          const inputType = await input.evaluate((el) => el.type);
          if (inputType !== "password") {
            emailInput = input;
            break;
          }
        }
        if (emailInput) break;
      }

      // 查找密码输入框
      const passwordInput = await page.$('input[type="password"]');

      // 查找登录按钮
      let submitButton = await page.$('button[type="submit"]');
      if (!submitButton) {
        submitButton = await page.$(".ant-btn-primary");
      }
      if (!submitButton) {
        // 通过 evaluate 查找包含"登录"文本的按钮
        const buttonHandle = await page.evaluateHandle(() => {
          const buttons = Array.from(document.querySelectorAll("button"));
          return buttons.find(
            (btn) =>
              btn.textContent?.includes("登录") ||
              btn.classList.contains("ant-btn-primary")
          );
        });
        const buttonElement = await buttonHandle.asElement();
        if (buttonElement) {
          submitButton = buttonElement;
        }
      }

      if (emailInput && passwordInput && submitButton) {
        // 清空并填写邮箱
        await emailInput.click({ clickCount: 3 }); // 三击选中所有文本
        await emailInput.type(email, { delay: 50 });

        // 清空并填写密码
        await passwordInput.click({ clickCount: 3 });
        await passwordInput.type(password, { delay: 50 });

        // 等待一下确保表单已更新
        await wait(500);

        // 点击登录按钮
        await submitButton.click();

        // 等待登录API调用完成（监听网络请求）
        await page
          .waitForResponse(
            (response) => {
              const url = response.url();
              return url.includes("/users/login") && response.status() !== 0;
            },
            { timeout: 10000 }
          )
          .catch(() => {
            console.warn("未检测到登录API响应，继续等待...");
          });

        // 等待页面跳转或状态更新
        await wait(2000);

        // 检查登录是否成功
        const loginSuccess = await page.evaluate(() => {
          // 检查 localStorage 中是否有 token
          const token = localStorage.getItem("token");
          const authStorage = localStorage.getItem("auth-storage");

          if (
            token ||
            (authStorage && JSON.parse(authStorage).state?.accessToken)
          ) {
            return true;
          }
          return false;
        });

        if (loginSuccess) {
          // 再次等待确保状态已更新
          await wait(1000);
          const currentUrl = page.url();
          console.log(`✓ 登录成功，当前URL: ${currentUrl}`);
          return true;
        } else {
          console.warn("⚠ 登录可能失败：未检测到 token");
          // 检查是否还在登录页
          const currentUrl = page.url();
          if (currentUrl.includes("/login")) {
            console.warn("仍在登录页，登录可能失败");
            return false;
          }
          // 如果已跳转，可能登录成功但token未及时更新
          return true;
        }
      } else {
        console.error("未找到登录表单元素");
        return false;
      }
    } catch (err) {
      console.error("登录过程出错:", err.message);
      return false;
    }
  } catch (error) {
    console.error("登录失败:", error.message);
    return false;
  }
}

// 截图函数
async function takeScreenshot(
  page,
  url,
  filename,
  description,
  requireAuth = false
) {
  try {
    console.log(`正在截图: ${description} (${url})`);
    await page.goto(url, { waitUntil: "networkidle2", timeout: 30000 });
    await wait(DELAY);

    // 检查是否被重定向到登录页（说明需要登录但未登录）
    const currentUrl = page.url();
    if (
      currentUrl.includes("/login") &&
      requireAuth &&
      !url.includes("/login")
    ) {
      console.warn(`⚠ 警告: 访问 ${url} 被重定向到登录页，可能需要先登录`);
      console.warn(`   当前URL: ${currentUrl}`);
      // 继续截图，但会在文件名中标记
      filename = filename.replace(".png", "-需要登录.png");
    }

    // 滚动页面以确保内容加载
    await page.evaluate(() => {
      window.scrollTo(0, document.body.scrollHeight);
    });
    await wait(1000);
    await page.evaluate(() => {
      window.scrollTo(0, 0);
    });
    await wait(1000);

    const filepath = path.join(SCREENSHOT_DIR, filename);
    await page.screenshot({
      path: filepath,
      fullPage: true,
      // PNG 格式不支持 quality 参数，只有 JPEG 格式支持
    });
    console.log(`✓ 已保存: ${filename}`);
  } catch (error) {
    console.error(`✗ 截图失败 ${description}:`, error.message);
  }
}

// 获取宠物ID（用于测试宠物详情页）
async function getPetId(page) {
  try {
    await page.goto(`${FRONTEND_URL}/pets`, { waitUntil: "networkidle2" });
    await wait(DELAY);

    // 尝试获取第一个宠物的链接
    const petLink = await page.$('a[href*="/pets/"]');
    if (petLink) {
      const href = await petLink.getAttribute("href");
      const match = href.match(/\/pets\/(\d+)/);
      if (match) {
        return match[1];
      }
    }
  } catch (error) {
    console.error("获取宠物ID失败:", error.message);
  }
  return "1"; // 默认ID
}

// 获取 Chrome 可执行文件路径
function getChromePath() {
  const os = require("os");
  const platform = os.platform();

  if (platform === "win32") {
    // Windows 常见 Chrome 安装路径
    const possiblePaths = [
      "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
      "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
      process.env.LOCALAPPDATA + "\\Google\\Chrome\\Application\\chrome.exe",
      process.env.PROGRAMFILES + "\\Google\\Chrome\\Application\\chrome.exe",
      process.env["PROGRAMFILES(X86)"] +
        "\\Google\\Chrome\\Application\\chrome.exe",
    ];

    for (const chromePath of possiblePaths) {
      if (fs.existsSync(chromePath)) {
        return chromePath;
      }
    }
  } else if (platform === "darwin") {
    // macOS
    return "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
  } else if (platform === "linux") {
    // Linux
    return "/usr/bin/google-chrome" || "/usr/bin/chromium-browser";
  }

  return null;
}

async function main() {
  console.log("开始截图任务...\n");

  // 尝试启动浏览器
  let browser;
  const launchOptions = {
    headless: false, // 显示浏览器窗口
    defaultViewport: { width: 1920, height: 1080 },
    args: ["--start-maximized", "--no-sandbox", "--disable-setuid-sandbox"],
  };

  try {
    // 首先尝试使用 Puppeteer 自带的浏览器
    browser = await puppeteer.launch(launchOptions);
    console.log("使用 Puppeteer 自带的浏览器\n");
  } catch (error) {
    console.log("Puppeteer 自带浏览器不可用，尝试使用系统 Chrome...\n");

    // 如果失败，尝试使用系统 Chrome
    const chromePath = getChromePath();
    if (chromePath && fs.existsSync(chromePath)) {
      launchOptions.executablePath = chromePath;
      try {
        browser = await puppeteer.launch(launchOptions);
        console.log(`使用系统 Chrome: ${chromePath}\n`);
      } catch (err) {
        console.error("无法启动浏览器:", err.message);
        console.error("\n请确保已安装 Chrome 浏览器");
        process.exit(1);
      }
    } else {
      console.error("未找到 Chrome 浏览器");
      console.error("请安装 Chrome 浏览器或确保 Puppeteer 已正确安装");
      process.exit(1);
    }
  }

  const page = await browser.newPage();

  try {
    // ========== 公开页面 ==========
    console.log("\n========== 公开页面 ==========");

    await takeScreenshot(page, `${FRONTEND_URL}/`, "01-首页.png", "首页");
    await takeScreenshot(
      page,
      `${FRONTEND_URL}/promotion`,
      "02-推广页.png",
      "推广页"
    );
    await takeScreenshot(
      page,
      `${FRONTEND_URL}/pets`,
      "03-宠物列表.png",
      "宠物列表"
    );

    // 获取宠物ID并截图详情页
    const petId = await getPetId(page);
    await takeScreenshot(
      page,
      `${FRONTEND_URL}/pets/${petId}`,
      "04-宠物详情.png",
      "宠物详情"
    );

    await takeScreenshot(
      page,
      `${FRONTEND_URL}/login`,
      "05-登录页.png",
      "登录页"
    );
    await takeScreenshot(
      page,
      `${FRONTEND_URL}/register`,
      "06-注册页.png",
      "注册页"
    );
    await takeScreenshot(
      page,
      `${FRONTEND_URL}/forgot-password`,
      "07-忘记密码.png",
      "忘记密码页"
    );

    // ========== 普通用户页面 ==========
    console.log("\n========== 普通用户页面 ==========");

    // 清除之前的登录状态
    await clearAuth(page);

    // 使用普通用户登录
    const userLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.user.email,
      TEST_ACCOUNTS.user.password
    );
    if (!userLoginSuccess) {
      console.error("普通用户登录失败，跳过用户页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/user-center`,
        "08-用户中心.png",
        "用户中心",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/pets/${petId}/apply`,
        "09-领养申请.png",
        "领养申请页",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/applications`,
        "10-申请列表.png",
        "申请列表",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/messages`,
        "11-消息中心.png",
        "消息中心",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/favorites`,
        "12-收藏列表.png",
        "收藏列表",
        true
      );
    }

    // ========== 志愿者页面 ==========
    console.log("\n========== 志愿者页面 ==========");

    // 清除之前的登录状态
    await clearAuth(page);

    // 使用志愿者账号登录
    const volunteerLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.volunteer.email,
      TEST_ACCOUNTS.volunteer.password
    );
    if (!volunteerLoginSuccess) {
      console.error("志愿者登录失败，跳过志愿者页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/applications/review`,
        "13-申请审核.png",
        "申请审核页（志愿者）",
        true
      );
    }

    // ========== 管理员页面 ==========
    console.log("\n========== 管理员页面 ==========");

    // 清除之前的登录状态
    await clearAuth(page);

    // 使用管理员账号登录
    const adminLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.admin.email,
      TEST_ACCOUNTS.admin.password
    );
    if (!adminLoginSuccess) {
      console.error("管理员登录失败，跳过管理员页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/dashboard`,
        "14-管理员仪表盘.png",
        "管理员仪表盘",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/users`,
        "15-用户管理.png",
        "用户管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/pets`,
        "16-宠物管理.png",
        "宠物管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/applications`,
        "17-申请管理.png",
        "申请管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/announcements`,
        "18-公告管理.png",
        "公告管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/logs`,
        "19-操作日志.png",
        "操作日志",
        true
      );
    }

    console.log("\n========== 截图任务完成！==========");
    console.log(`所有截图已保存到: ${SCREENSHOT_DIR}`);
  } catch (error) {
    console.error("截图过程中出现错误:", error);
  } finally {
    await browser.close();
  }
}

// 运行脚本
main().catch(console.error);
