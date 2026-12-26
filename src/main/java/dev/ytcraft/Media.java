package dev.ytcraft;

import net.dimaskama.mcef.api.MCEFBrowser;
import org.cef.browser.CefFrame;

/** Pause and resume for both browsers. */
public final class Media {
    private static final String PAUSE = "document.querySelectorAll('video').forEach(v=>v.pause())";
    private static final String TOGGLE = "(()=>{const v=[...document.querySelectorAll('video')];"
            + "const p=v.filter(e=>!e.paused);if(p.length){p.forEach(e=>e.pause());return;}"
            + "const t=v.find(e=>{const r=e.getBoundingClientRect();"
            + "return r.height>0&&r.top<innerHeight/2&&r.bottom>innerHeight/2;})||v[0];if(t)t.play();})()";

    private static void run(MCEFBrowser browser, String js) {
        if (browser == null) return;
        CefFrame f = browser.getCefBrowser().getMainFrame();
        if (f != null) f.executeJavaScript(js, f.getURL(), 0);
    }

    public static void pause(MCEFBrowser browser) {
        run(browser, PAUSE);
    }

    public static void toggle(MCEFBrowser browser) {
        run(browser, TOGGLE);
    }
}
