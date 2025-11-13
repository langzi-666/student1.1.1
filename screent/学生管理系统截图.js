const puppeteer = require("puppeteer");
const fs = require("fs");
const path = require("path");

// 配置
const FRONTEND_URL = "http://localhost:5173";
const BACKEND_URL = "http://localhost:8082";
const SCREENSHOT_DIR = path.join(__dirname, "screenshots");
const DELAY = 2000; // 页面加载等待时间（毫秒）

// 等待函数
function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

// 测试账号（需要根据实际数据库配置）
const TEST_ACCOUNTS = {
  admin: {
    username: "admin",
    password: "123456",
  },
  teacher: {
    username: "teacher1",
    password: "123456",
  },
  student: {
    username: "student1",
    password: "123456",
  },
};

// 确保截图目录存在
if (!fs.existsSync(SCREENSHOT_DIR)) {
  fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });
}

// 清除登录状态
async function clearAuth(page) {
  await page.evaluate(() => {
    localStorage.clear();
    sessionStorage.clear();
  });
  await wait(500);
}

// 登录函数
async function login(page, username, password, userType = "student") {
  try {
    console.log(`正在登录: ${username} (${userType})`);
    await page.goto(`${FRONTEND_URL}/login`, { waitUntil: "networkidle2" });
    await wait(DELAY);

    // 等待表单加载
    await page.waitForSelector("form, .ant-form, .login-form", { timeout: 10000 });
    await wait(1000);

    // 查找用户名输入框
    const usernameSelectors = [
      'input[placeholder*="用户名"]',
      'input[placeholder*="账号"]',
      'input[name="username"]',
      'input[id="username"]',
      'input[type="text"]',
      ".ant-input",
    ];

    let usernameInput = null;
    for (const selector of usernameSelectors) {
      const inputs = await page.$$(selector);
      for (const input of inputs) {
        const inputType = await input.evaluate((el) => el.type);
        if (inputType !== "password") {
          usernameInput = input;
          break;
        }
      }
      if (usernameInput) break;
    }

    // 查找密码输入框
    const passwordInput = await page.$('input[type="password"]');

    // 查找登录按钮
    let submitButton = await page.$('button[type="submit"]');
    if (!submitButton) {
      submitButton = await page.$(".ant-btn-primary");
    }
    if (!submitButton) {
      const buttonHandle = await page.evaluateHandle(() => {
        const buttons = Array.from(document.querySelectorAll("button"));
        return buttons.find(
          (btn) =>
            btn.textContent?.includes("登录") ||
            btn.textContent?.includes("登陆") ||
            btn.classList.contains("ant-btn-primary")
        );
      });
      const buttonElement = await buttonHandle.asElement();
      if (buttonElement) {
        submitButton = buttonElement;
      }
    }

    if (usernameInput && passwordInput && submitButton) {
      // 填写用户名
      await usernameInput.click({ clickCount: 3 });
      await usernameInput.type(username, { delay: 50 });

      // 填写密码
      await passwordInput.click({ clickCount: 3 });
      await passwordInput.type(password, { delay: 50 });

      await wait(500);

      // 点击登录按钮
      await submitButton.click();

      // 等待登录响应
      await page
        .waitForResponse(
          (response) => {
            const url = response.url();
            return (url.includes("/login") || url.includes("/auth")) && response.status() !== 0;
          },
          { timeout: 10000 }
        )
        .catch(() => {
          console.warn("未检测到登录API响应，继续等待...");
        });

      await wait(2000);

      // 检查登录是否成功
      const loginSuccess = await page.evaluate(() => {
        const token = localStorage.getItem("token") || 
                     localStorage.getItem("authToken") ||
                     sessionStorage.getItem("token");
        return !!token;
      });

      if (loginSuccess) {
        await wait(1000);
        const currentUrl = page.url();
        console.log(`✓ 登录成功，当前URL: ${currentUrl}`);
        return true;
      } else {
        console.warn("⚠ 登录可能失败：未检测到 token");
        const currentUrl = page.url();
        if (!currentUrl.includes("/login")) {
          return true; // 已跳转，可能登录成功
        }
        return false;
      }
    } else {
      console.error("未找到登录表单元素");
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

    // 检查是否被重定向到登录页
    const currentUrl = page.url();
    if (
      currentUrl.includes("/login") &&
      requireAuth &&
      !url.includes("/login")
    ) {
      console.warn(`⚠ 警告: 访问 ${url} 被重定向到登录页，可能需要先登录`);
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
    });
    console.log(`✓ 已保存: ${filename}`);
  } catch (error) {
    console.error(`✗ 截图失败 ${description}:`, error.message);
  }
}

// 获取Chrome可执行文件路径
function getChromePath() {
  const os = require("os");
  const platform = os.platform();

  if (platform === "win32") {
    const possiblePaths = [
      "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
      "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
      process.env.LOCALAPPDATA + "\\Google\\Chrome\\Application\\chrome.exe",
      process.env.PROGRAMFILES + "\\Google\\Chrome\\Application\\chrome.exe",
      process.env["PROGRAMFILES(X86)"] + "\\Google\\Chrome\\Application\\chrome.exe",
    ];

    for (const chromePath of possiblePaths) {
      if (fs.existsSync(chromePath)) {
        return chromePath;
      }
    }
  } else if (platform === "darwin") {
    return "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
  } else if (platform === "linux") {
    return "/usr/bin/google-chrome" || "/usr/bin/chromium-browser";
  }

  return null;
}

async function main() {
  console.log("开始学生管理系统截图任务...\n");

  // 启动浏览器
  let browser;
  const launchOptions = {
    headless: false,
    defaultViewport: { width: 1920, height: 1080 },
    args: ["--start-maximized", "--no-sandbox", "--disable-setuid-sandbox"],
  };

  try {
    browser = await puppeteer.launch(launchOptions);
    console.log("使用 Puppeteer 自带的浏览器\n");
  } catch (error) {
    console.log("Puppeteer 自带浏览器不可用，尝试使用系统 Chrome...\n");
    const chromePath = getChromePath();
    if (chromePath && fs.existsSync(chromePath)) {
      launchOptions.executablePath = chromePath;
      try {
        browser = await puppeteer.launch(launchOptions);
        console.log(`使用系统 Chrome: ${chromePath}\n`);
      } catch (err) {
        console.error("无法启动浏览器:", err.message);
        process.exit(1);
      }
    } else {
      console.error("未找到 Chrome 浏览器");
      process.exit(1);
    }
  }

  const page = await browser.newPage();

  try {
    // ========== 公开页面 ==========
    console.log("\n========== 公开页面 ==========");

    await takeScreenshot(page, `${FRONTEND_URL}/`, "01-首页.png", "首页");
    await takeScreenshot(page, `${FRONTEND_URL}/login`, "02-登录页.png", "登录页");
    await takeScreenshot(page, `${FRONTEND_URL}/about`, "03-关于页面.png", "关于页面");

    // ========== 学生用户页面 ==========
    console.log("\n========== 学生用户页面 ==========");

    await clearAuth(page);
    const studentLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.student.username,
      TEST_ACCOUNTS.student.password,
      "student"
    );

    if (!studentLoginSuccess) {
      console.error("学生用户登录失败，跳过学生页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/student/dashboard`,
        "04-学生仪表盘.png",
        "学生仪表盘",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/student/profile`,
        "05-学生个人信息.png",
        "学生个人信息",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/student/grades`,
        "06-学生成绩查询.png",
        "学生成绩查询",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/student/courses`,
        "07-学生课程列表.png",
        "学生课程列表",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/student/notices`,
        "08-学生通知公告.png",
        "学生通知公告",
        true
      );
    }

    // ========== 教师用户页面 ==========
    console.log("\n========== 教师用户页面 ==========");

    await clearAuth(page);
    const teacherLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.teacher.username,
      TEST_ACCOUNTS.teacher.password,
      "teacher"
    );

    if (!teacherLoginSuccess) {
      console.error("教师用户登录失败，跳过教师页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/teacher/dashboard`,
        "09-教师仪表盘.png",
        "教师仪表盘",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/teacher/students`,
        "10-教师学生管理.png",
        "教师学生管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/teacher/grades`,
        "11-教师成绩管理.png",
        "教师成绩管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/teacher/courses`,
        "12-教师课程管理.png",
        "教师课程管理",
        true
      );
    }

    // ========== 管理员页面 ==========
    console.log("\n========== 管理员页面 ==========");

    await clearAuth(page);
    const adminLoginSuccess = await login(
      page,
      TEST_ACCOUNTS.admin.username,
      TEST_ACCOUNTS.admin.password,
      "admin"
    );

    if (!adminLoginSuccess) {
      console.error("管理员登录失败，跳过管理员页面截图");
    } else {
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/dashboard`,
        "13-管理员仪表盘.png",
        "管理员仪表盘",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/students`,
        "14-学生信息管理.png",
        "学生信息管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/teachers`,
        "15-教师信息管理.png",
        "教师信息管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/classes`,
        "16-班级管理.png",
        "班级管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/courses`,
        "17-课程管理.png",
        "课程管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/grades`,
        "18-成绩管理.png",
        "成绩管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/notices`,
        "19-通知公告管理.png",
        "通知公告管理",
        true
      );
      await takeScreenshot(
        page,
        `${FRONTEND_URL}/admin/system`,
        "20-系统设置.png",
        "系统设置",
        true
      );
    }

    // ========== API文档页面 ==========
    console.log("\n========== API文档页面 ==========");
    
    await takeScreenshot(
      page,
      `${BACKEND_URL}/doc.html`,
      "21-API文档.png",
      "Knife4j API文档"
    );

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
