// Usage: node print_pdf.js <input.html> <output.pdf>
// Prints an HTML file to PDF with a Chromium-based browser (BROWSER env variable).
const puppeteer = require("puppeteer-core");
const { pathToFileURL } = require("url");
const path = require("path");

(async () => {
  const [, , input, output] = process.argv;
  if (!input || !output) {
    console.error("usage: node print_pdf.js <input.html> <output.pdf>");
    process.exit(2);
  }
  const browser = await puppeteer.launch({
    executablePath: process.env.BROWSER,
    headless: true,
    args: ["--no-sandbox", "--disable-gpu", "--font-render-hinting=none"],
  });
  try {
    const page = await browser.newPage();
    await page.goto(pathToFileURL(path.resolve(input)).href, { waitUntil: "networkidle0", timeout: 120000 });
    await page.evaluate(() => document.fonts.ready);
    // make sure every SVG finished decoding before printing
    await page.evaluate(() =>
      Promise.all(Array.from(document.images).map((img) => (img.decode ? img.decode().catch(() => {}) : null)))
    );
    await page.emulateMediaType("print");
    await page.pdf({
      path: path.resolve(output),
      preferCSSPageSize: true,
      printBackground: true,
      displayHeaderFooter: true,
      headerTemplate: "<div></div>",
      footerTemplate:
        '<div style="width:100%;font-size:8px;color:#5b6577;padding:0 14mm;display:flex;justify-content:space-between;font-family:Segoe UI,Arial,sans-serif;">' +
        "<span>Online Shop - System Modeling Report</span>" +
        '<span><span class="pageNumber"></span> / <span class="totalPages"></span></span></div>',
      outline: true,
      tagged: true,
    });
  } finally {
    await browser.close();
  }
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
