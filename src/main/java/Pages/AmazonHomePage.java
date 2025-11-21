package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class KsrtcHomePage {

    WebDriver driver;
    WebDriverWait wait;

    By FROM = By.id("fromCity_chosen");
    By TO = By.id("toCity_chosen");
    By datePicker = By.id("departDate");
    By searchButton = By.id("submitSearch");

    private final Duration DEFAULT_WAIT = Duration.ofSeconds(15);

    public KsrtcHomePage(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_WAIT);
    }

    public void openHomePage(){
        driver.get("https://ksrtc.in/oprs-web/guest/home.do?h=1");
    }

    /**
     * يحدد from و to في حال كانت القوائم custom (chosen/select2 style).
     * إذا مررت null أو "" سيتم استخدام القيم الافتراضية CHIKKAMAGALURU -> BENGALURU.
     */
    public void selectRoute(String from, String to){
        String f = (from == null || from.trim().isEmpty()) ? "CHIKKAMAGALURU" : from;
        String t = (to == null || to.trim().isEmpty()) ? "BENGALURU" : to;
        setFrom(f);
        setTo(t);
    }

    // دوال مباشرة لاختيار القيمين (تستدعي نفس المنطق)
    public void selectChikkamagaluruToBengaluru() {
        selectRoute("CHIKKAMAGALURU", "BENGALURU");
    }

    public void setFrom(String from) {
        // افتح الـ FROM container
        wait.until(ExpectedConditions.elementToBeClickable(FROM)).click();

        // حاول إيجاد input داخل الحاوية ثم اكتب القيمة
        By fromInput = By.xpath("//div[@id='fromCity_chosen']//input | //div[contains(@class,'fromCity') or @id='fromCity_chosen']//input");
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(fromInput));
        input.clear();
        input.sendKeys(from);

        // اضغط أول اقتراح يطابق النص (case-insensitive)
        By suggestion = By.xpath("(.//div[@id='fromCity_chosen']//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                + from.toLowerCase() + "')])[1]");
        try {
            WebElement item = wait.until(ExpectedConditions.elementToBeClickable(suggestion));
            safeClick(item);
        } catch (TimeoutException te) {
            // محاولة أوسع على مستوى الصفحة لو الاقتراح داخل الحاوية لم يظهر
            By global = By.xpath("(.//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                    + from.toLowerCase() + "')])[1]");
            WebElement fallback = wait.until(ExpectedConditions.elementToBeClickable(global));
            safeClick(fallback);
        }
    }

    public void setTo(String to) {
        // افتح الـ TO container
        wait.until(ExpectedConditions.elementToBeClickable(TO)).click();

        // input داخل حاوية TO
        By toInput = By.xpath("//div[@id='toCity_chosen']//input | //div[contains(@class,'toCity') or @id='toCity_chosen']//input");
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(toInput));
        input.clear();
        input.sendKeys(to);

        // اضغط أول اقتراح يطابق النص (case-insensitive)
        By suggestion = By.xpath("(.//div[@id='toCity_chosen']//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                + to.toLowerCase() + "')])[1]");
        try {
            WebElement item = wait.until(ExpectedConditions.elementToBeClickable(suggestion));
            safeClick(item);
        } catch (TimeoutException te) {
            By global = By.xpath("(.//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                    + to.toLowerCase() + "')])[1]");
            WebElement fallback = wait.until(ExpectedConditions.elementToBeClickable(global));
            safeClick(fallback);
        }
    }

    public void selectArrivalDate(){
        wait.until(ExpectedConditions.elementToBeClickable(datePicker)).click();
        By availableDay = By.xpath("//td[contains(@class,'available')][1]");
        WebElement day = wait.until(ExpectedConditions.elementToBeClickable(availableDay));
        safeClick(day);
    }

    public void clickSearchBus(){
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
    }

    // كليك آمن: normal click -> Actions -> JS
    private void safeClick(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            el.click();
        } catch (Exception e1) {
            try {
                new Actions(driver).moveToElement(el).pause(Duration.ofMillis(120)).click().perform();
            } catch (Exception e2) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
            }
        }
    }
}
