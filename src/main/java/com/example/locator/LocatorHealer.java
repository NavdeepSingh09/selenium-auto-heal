/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:00 a.m.
 */
package com.example.locator;

import com.example.llm.prompts.AITestEnhancer;
import com.example.llm.prompts.SmartElementLocator;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.IOException;
import java.util.*;

public class LocatorHealer {
    private WebDriver driver;
    private LocatorStore store;
    private int waitSec = 5;
    private static final String apiKey = System.getProperty("api");
    private static final String model = "gpt-4o";//gpt-3.5-turbo
    AITestEnhancer aiEnhancer = new AITestEnhancer(apiKey, model);

    public LocatorHealer(WebDriver driver, LocatorStore store) {
        this.driver = driver;
        this.store = store;
    }

    public WebElement find(String locatorKey, String friendlyName) throws IOException {
        Locator locator = store.get(locatorKey);
        if (locator == null) throw new NoSuchElementException("No locator for key: " + locatorKey);
        WebElement el = tryLocate(locator);
        if (el != null) return el;

        // attempt healing
        WebElement healed = attemptHeal(locatorKey, locator, friendlyName);
        if (healed != null) return healed;

        throw new NoSuchElementException("Element not found and healing failed for: " + locatorKey);
    }

    private WebElement tryLocate(Locator locator) {
        try {
            By by = toBy(locator);
            WebDriverWait wait = new WebDriverWait(driver, waitSec);
            return wait.until(ExpectedConditions.presenceOfElementLocated(by));
        } catch (Exception e) {
            return null;
        }
    }

    private WebElement tryLocate(By by) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, waitSec);
            return wait.until(ExpectedConditions.presenceOfElementLocated(by));
        } catch (Exception e) {
            return null;
        }
    }

    private By toBy(Locator l) {
        String t = l.getType();
        if ("css".equalsIgnoreCase(t)) return By.cssSelector(l.getValue());
        if ("xpath".equalsIgnoreCase(t)) return By.xpath(l.getValue());
        if ("id".equalsIgnoreCase(t)) return By.id(l.getValue());
        if ("name".equalsIgnoreCase(t)) return By.name(l.getValue());
        if ("linkText".equalsIgnoreCase(t)) return By.linkText(l.getValue());
        if ("partialLinkText".equalsIgnoreCase(t)) return By.partialLinkText(l.getValue());
        // fallback: treat as css
        return By.cssSelector(l.getValue());
    }

    private WebElement attemptHeal(String key, Locator original, String friendlyName) throws IOException {
        // llm strategy using openai
        SmartElementLocator smartLocator = new SmartElementLocator(driver, aiEnhancer);
        WebElement ele = smartLocator.findElementSmart(friendlyName);
        By locator = smartLocator.locatorBy(friendlyName);

        List<Locator> candidates = generateCandidatesFromAI(original, locator);
        for (Locator cand : candidates) {
            WebElement el = tryLocate(cand);
            if (el != null) {
                cand.setSource("healed");
                store.put(key, cand);
                return el;
            }
        }
        return null;
    }

    private List<Locator> generateCandidates(Locator orig) {
        List<Locator> list = new ArrayList<>();
        try {
            if ("xpath".equalsIgnoreCase(orig.getType())) {
                String xp = orig.getValue();
                // remove indexes like [1], [2]
                String simplified = xp.replaceAll("\\$\\d+\\$", "");
                if (!simplified.equals(xp)) list.add(new Locator(orig.getKey(), "xpath", simplified, "heuristic"));
                // try converting attribute equality to contains()
                String containsXp = xp.replaceAll("@([a-zA-Z\\-]+)='([^']+)'", "contains(@$1,'$2')");
                if (!containsXp.equals(xp)) list.add(new Locator(orig.getKey(), "xpath", containsXp, "heuristic"));
                // try using text()
                if (xp.contains("text()") == false) {
                    // naive attempt: use last node's tag
                    String lastSegment = xp.substring(xp.lastIndexOf("/") + 1);
                    String tag = lastSegment.split("\\[")[0];
                    if (!tag.isEmpty()) {
                        String textXp = "//" + tag + "[normalize-space(text())]";
                        list.add(new Locator(orig.getKey(), "xpath", textXp, "heuristic"));
                    }
                }
            } else if ("css".equalsIgnoreCase(orig.getType())) {
                String css = orig.getValue();
                // If contains nth-child remove :nth-child(n)
                String simplified = css.replaceAll(":nth-child\\$\\d+\\$$", "");
                if (!simplified.equals(css)) list.add(new Locator(orig.getKey(), "css", simplified, "heuristic"));
                // If long chained selector, try the last part
                if (css.contains(">")) {
                    String last = css.substring(css.lastIndexOf(">") + 1).trim();
                    list.add(new Locator(orig.getKey(), "css", last, "heuristic"));
                }
            } else if ("id".equalsIgnoreCase(orig.getType()) || "name".equalsIgnoreCase(orig.getType())) {
                // fallback to css using attribute
                String attr = "id".equalsIgnoreCase(orig.getType()) ? "id" : "name";
                list.add(new Locator(orig.getKey(), "css", "[" + attr + "='" + orig.getValue() + "']", "heuristic"));
                // try xpath
                list.add(new Locator(orig.getKey(), "xpath", "//*[@" + attr + "='" + orig.getValue() + "']", "heuristic"));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private List<Locator> generateCandidatesFromAI(Locator orig, By locator) {
        List<Locator> list = new ArrayList<>();
        if (locator.toString().contains("cssSelector")) {
            list.add(new Locator(orig.getKey(), "css", separateLocatorValue(locator.toString()), "llm"));
        } else if (locator.toString().contains("xpath")) {
            list.add(new Locator(orig.getKey(), "xpath", separateLocatorValue(locator.toString()), "llm"));
        }
        return list;
    }

    private String separateLocatorValue(String locator) {
        try {
            String[] locatorValue = locator.split(": ");
            return locatorValue[1];
        } catch (Exception e) {
            System.out.println("Issue with locator splitting");
            return locator;
        }
    }

    private List<Locator> generateCandidatesFromDom(Locator orig) {
        List<Locator> list = new ArrayList<>();
        try {
            // naive approach: search elements by tag name or common attributes and score similarity
            // Example: if original is xpath like //button[@id='login'], try find all buttons and match by class/aria/placeholder
            String tag = guessTagFromLocator(orig);
            List<WebElement> elements = driver.findElements(By.tagName(tag != null ? tag : "input"));
            Map<WebElement, Integer> score = new HashMap<>();
            for (WebElement e : elements) {
                int s = 0;
                // compare class
                String cls = safeGet(e, "class");
                if (cls != null && orig.getValue() != null && orig.getValue().contains(cls.split(" ")[0])) s += 2;
                // compare placeholder/text
                String placeholder = safeGet(e, "placeholder");
                if (placeholder != null && orig.getValue() != null && orig.getValue().contains(placeholder)) s += 2;
                // aria-label
                String aria = safeGet(e, "aria-label");
                if (aria != null && orig.getValue() != null && orig.getValue().contains(aria)) s += 2;
                // id similarity
                String id = safeGet(e, "id");
                if (id != null && orig.getValue() != null && orig.getValue().contains(id)) s += 3;
                score.put(e, s);
            }
            // pick top candidates
            List<Map.Entry<WebElement, Integer>> sorted = new ArrayList<>(score.entrySet());
            sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
            int limit = Math.min(5, sorted.size());
            for (int i = 0; i < limit; i++) {
                WebElement e = sorted.get(i).getKey();
                String id = safeGet(e, "id");
                String css = null;
                if (id != null && !id.isEmpty()) css = "#" + id;
                else {
                    String cls = safeGet(e, "class");
                    if (cls != null && !cls.isEmpty()) {
                        String firstCls = cls.split("\\s+")[0];
                        css = e.getTagName() + "." + firstCls;
                    } else {
                        css = e.getTagName();
                    }
                }
                list.add(new Locator(orig.getKey(), "css", css, "dom-heuristic"));
                // also try xpath via position (not ideal but fallback)
                String xpath = buildXPath(e);
                list.add(new Locator(orig.getKey(), "xpath", xpath, "dom-heuristic"));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private String safeGet(WebElement e, String attr) {
        try {
            return e.getAttribute(attr);
        } catch (Exception ex) {
            return null;
        }
    }

    private String guessTagFromLocator(Locator l) {
        String v = l.getValue();
        if (v == null) return null;
        // naive guesses
        if (v.contains("button") || v.contains("btn")) return "button";
        if (v.contains("input") || v.contains("type='text'")) return "input";
        if (v.contains("a") || v.toLowerCase().contains("link")) return "a";
        return "div";
    }

    private String buildXPath(WebElement el) {
        // build a simple absolute-like xpath using attributes (best-effort)
        String tag = el.getTagName();
        String id = safeGet(el, "id");
        if (id != null && !id.isEmpty()) return "//*[@" + "id='" + id + "']";
        String cls = safeGet(el, "class");
        if (cls != null && !cls.isEmpty()) {
            String c = cls.split("\\s+")[0];
            return "//" + tag + "[contains(@class,'" + c + "')]";
        }
        // fallback: use text
        String txt = el.getText();
        if (txt != null && !txt.trim().isEmpty()) {
            String t = txt.trim();
            if (t.length() > 50) t = t.substring(0, 50);
            return "//" + tag + "[contains(normalize-space(.),'" + t + "')]";
        }
        return "//" + tag;
    }
}
