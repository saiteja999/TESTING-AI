package dev.testingai;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.testingai.extract.PageElementExtractor;
import dev.testingai.llm.LlmConfig;
import dev.testingai.llm.LocatorGenerator;
import dev.testingai.model.ElementLocatorResult;
import dev.testingai.model.ExtractedElement;
import dev.testingai.output.RunArtifacts;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * POC runner: Chrome → open URL → extract elements → close browser → LM Studio → print locator JSON.
 *
 * <p>The browser is closed <em>before</em> the LLM call so Chrome and the local model are less likely to
 * contend for the same GPU (which otherwise can stall generation until HTTP timeout).
 *
 * <p>Optional XPath probe: run JVM with {@code -Dpoc.probe=true} to open a second browser session after
 * the LLM returns and try the first primary XPath on the same URL.
 *
 * <p>Start LM Studio local server first. Defaults: {@code LLM_BASE_URL=http://127.0.0.1:1234},
 * {@code LLM_MODEL=qwen/qwen3-4b}.
 */
public final class PocMain {

  public static void main(String[] args) throws Exception {
    if (args.length < 1) {
      System.err.println("Usage: PocMain <url> [maxElements]");
      System.err.println("Example: PocMain https://example.com 5");
      System.err.println("Optional: -Dpoc.probe=true to verify first XPath in a new browser session.");
      System.exit(1);
    }

    String url = args[0];
    int maxElements = args.length > 1 ? Integer.parseInt(args[1]) : 5;

    ObjectMapper mapper = new ObjectMapper();
    LlmConfig llm = LlmConfig.fromEnv();
    PageElementExtractor extractor = new PageElementExtractor(mapper);
    LocatorGenerator generator = new LocatorGenerator(mapper, llm);

    List<ExtractedElement> batch;
    int extractedTotal;
    WebDriver driver = new ChromeDriver();
    try {
      driver.get(url);
      List<ExtractedElement> found = extractor.extract(driver);
      extractedTotal = found.size();
      batch =
          found.size() <= maxElements ? found : found.subList(0, maxElements);
      System.err.println(
          "Extracted " + found.size() + " element(s); batch size " + batch.size() + ". Closing browser…");
    } finally {
      driver.quit();
    }

    System.err.println("Calling local LLM at " + llm.chatCompletionsEndpoint() + " …");
    List<ElementLocatorResult> locators = generator.generate(batch);

    var runDir =
        RunArtifacts.writeRun(mapper, llm, url, extractedTotal, batch, locators);
    System.err.println("Saved run under " + runDir);

    String out = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(locators);
    System.out.println(out);

    if (Boolean.getBoolean("poc.probe")) {
      WebDriver probeDriver = new ChromeDriver();
      try {
        probeDriver.get(url);
        tryProbeFirstXPath(probeDriver, locators);
      } finally {
        probeDriver.quit();
      }
    }
  }

  private static void tryProbeFirstXPath(WebDriver driver, List<ElementLocatorResult> locators) {
    if (locators.isEmpty()) {
      return;
    }
    String xp = locators.get(0).getLocators().getPrimary();
    if (xp == null || xp.isBlank()) {
      System.err.println("Probe: no primary XPath on first result.");
      return;
    }
    try {
      WebElement el = driver.findElement(By.xpath(xp));
      System.err.println("Probe: primary XPath matched tag <" + el.getTagName() + ">.");
    } catch (Exception e) {
      System.err.println("Probe: primary XPath did not find an element: " + e.getMessage());
    }
  }
}
