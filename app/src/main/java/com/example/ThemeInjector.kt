package com.example

import org.json.JSONObject
import java.util.Locale

object ThemeInjector {

    private const val STYLE_ELEMENT_ID = "kinh-liquid-theme-style"

    fun buildThemeInjectionScript(theme: AppVisualTheme, opacity: Float): String {
        if (theme == AppVisualTheme.GOOGLE_ORIGINAL) {
            return buildRemovalScript()
        }

        val clampedOpacity = opacity.coerceIn(0.50f, 0.95f)
        val css = when (theme) {
            AppVisualTheme.CEMENT_ORANGE -> buildCementOrangeCss(clampedOpacity)
            AppVisualTheme.COSMIC_GLASS -> buildCosmicGlassCss(clampedOpacity)
            AppVisualTheme.GOOGLE_ORIGINAL -> ""
        }

        val cssJson = JSONObject.quote(css)

        return """
            (function() {
                try {
                    var host = (window.location && window.location.hostname) ? window.location.hostname : '';
                    if (host.indexOf('gemini.google.com') === -1) {
                        return;
                    }
                    var styleId = '$STYLE_ELEMENT_ID';
                    var cssText = $cssJson;

                    function lockViewport() {
                        var head = document.head || document.documentElement;
                        if (!head) return;
                        var vp = document.querySelector('meta[name="viewport"]');
                        var desired = 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover';
                        if (!vp) {
                            vp = document.createElement('meta');
                            vp.name = 'viewport';
                            vp.content = desired;
                            head.appendChild(vp);
                        } else if (vp.content.indexOf('maximum-scale=1.0') === -1) {
                            vp.content = desired;
                        }
                    }

                    function applyStyle() {
                        var head = document.head || document.documentElement;
                        if (!head) return;
                        var styleEl = document.getElementById(styleId);
                        if (!styleEl) {
                            styleEl = document.createElement('style');
                            styleEl.id = styleId;
                            styleEl.type = 'text/css';
                            head.appendChild(styleEl);
                        }
                        if (styleEl.textContent !== cssText) {
                            styleEl.textContent = cssText;
                        }
                    }

                    lockViewport();
                    applyStyle();

                    if (window.__kinhThemeObserver) {
                        window.__kinhThemeObserver.disconnect();
                    }
                    var debounceTimer = null;
                    window.__kinhThemeObserver = new MutationObserver(function() {
                        if (debounceTimer) return;
                        debounceTimer = setTimeout(function() {
                            debounceTimer = null;
                            if (!document.getElementById(styleId)) {
                                applyStyle();
                            }
                        }, 200);
                    });
                    if (document.documentElement) {
                        window.__kinhThemeObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true
                        });
                    }
                } catch (e) {
                    console.warn('KinhThemeInjector error:', e);
                }
            })();
        """.trimIndent()
    }

    private fun buildRemovalScript(): String {
        return """
            (function() {
                try {
                    if (window.__kinhThemeObserver) {
                        window.__kinhThemeObserver.disconnect();
                        window.__kinhThemeObserver = null;
                    }
                    var styleEl = document.getElementById('$STYLE_ELEMENT_ID');
                    if (styleEl && styleEl.parentNode) {
                        styleEl.parentNode.removeChild(styleEl);
                    }
                } catch (e) {}
            })();
        """.trimIndent()
    }

    private fun buildCementOrangeCss(opacity: Float): String {
        val bubbleAlpha = formatAlpha(opacity)
        val inputAlpha = formatAlpha((opacity + 0.08f).coerceAtMost(0.95f))
        val sidebarAlpha = formatAlpha((opacity + 0.12f).coerceAtMost(0.96f))

        return """
            :root {
                --kinh-bg: #26292E;
                --kinh-glass: rgba(46, 50, 56, $bubbleAlpha);
                --kinh-glass-input: rgba(40, 44, 50, $inputAlpha);
                --kinh-sidebar: rgba(34, 37, 42, $sidebarAlpha);
                --kinh-border: rgba(255, 122, 0, 0.45);
                --kinh-text: #F2F4F7;
                color-scheme: dark !important;
            }

            html, body {
                background-color: #26292E !important;
                background-image:
                    radial-gradient(circle at 15% 12%, rgba(255, 122, 0, 0.11) 0%, transparent 44%),
                    radial-gradient(circle at 86% 84%, rgba(255, 145, 50, 0.09) 0%, transparent 46%) !important;
                color: var(--kinh-text) !important;
                max-width: 100vw !important;
                overflow-x: hidden !important;
            }

            /* Preserve Gemini's native sidenav layout geometry — only theme background colors */
            bard-app, chat-app, chat-window, main,
            mat-sidenav-container, .mat-drawer-container,
            mat-sidenav-content, .mat-drawer-content,
            .content-container, .chat-history, infinite-scroller,
            .bottom-container, input-area-v2, .input-area-container {
                background-color: transparent !important;
                color: var(--kinh-text) !important;
                box-sizing: border-box !important;
            }

            header, bard-header, top-bar-actions, .top-bar {
                background-color: rgba(38, 41, 46, $sidebarAlpha) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border-bottom: 1px solid rgba(255, 122, 0, 0.30) !important;
            }

            mat-sidenav, bard-sidenav, side-navigation-content,
            .mat-drawer, .mat-drawer-inner-container {
                background-color: var(--kinh-sidebar) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                box-shadow: 4px 0 18px rgba(10, 12, 16, 0.55) !important;
                color: var(--kinh-text) !important;
            }

            /* Chat bubbles: frosted glass + rounded corners + 1px thin orange border */
            user-query .query-content,
            user-query-content,
            .user-query-bubble-with-background,
            model-response .response-container-content,
            .response-container,
            structured-content-container,
            response-container {
                background-color: var(--kinh-glass) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid rgba(255, 122, 0, 0.45) !important;
                border-radius: 18px !important;
                box-shadow:
                    -3px -3px 8px rgba(56, 60, 68, 0.45),
                    4px 5px 12px rgba(14, 16, 20, 0.55) !important;
                box-sizing: border-box !important;
                color: var(--kinh-text) !important;
            }

            /* Prompt input box */
            .text-input-field,
            input-container .input-area,
            input-area-v2 .input-area,
            .input-area-container .input-area,
            fieldset.input-area,
            .prompt-input-container {
                background-color: var(--kinh-glass-input) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid rgba(255, 122, 0, 0.45) !important;
                border-radius: 18px !important;
                box-shadow:
                    -3px -3px 8px rgba(56, 60, 68, 0.40),
                    4px 5px 14px rgba(14, 16, 20, 0.60) !important;
                box-sizing: border-box !important;
            }

            rich-textarea, .ql-editor, textarea, [contenteditable="true"] {
                color: #F8FAFC !important;
                caret-color: #FF7A00 !important;
            }

            .ql-editor.ql-blank::before,
            textarea::placeholder {
                color: rgba(212, 218, 226, 0.70) !important;
            }

            pre, code, .code-block, code-block {
                background-color: rgba(22, 25, 30, 0.90) !important;
                border: 1px solid rgba(255, 122, 0, 0.30) !important;
                border-radius: 12px !important;
                color: #F5F7FA !important;
                max-width: 100% !important;
                overflow-x: auto !important;
            }

            a {
                color: #FF9A3D !important;
            }

            button, [role="button"], .mat-mdc-icon-button, .mdc-icon-button,
            mat-icon, .google-symbols, .material-symbols-outlined {
                opacity: 1 !important;
                visibility: visible !important;
            }

            button[aria-label*="Send"], button[aria-label*="Gửi"],
            .send-button, button.submit {
                background: linear-gradient(135deg, #FF7A00, #FF9A3D) !important;
                color: #1A1C20 !important;
                border-radius: 50% !important;
            }

            .cdk-overlay-pane .mat-mdc-menu-panel,
            .mat-mdc-dialog-surface,
            .mdc-menu-surface {
                background-color: rgba(38, 41, 46, 0.96) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid rgba(255, 122, 0, 0.45) !important;
                border-radius: 16px !important;
                color: #F3F5F8 !important;
            }
        """.trimIndent()
    }

    private fun buildCosmicGlassCss(opacity: Float): String {
        val bubbleAlpha = formatAlpha(opacity)
        val inputAlpha = formatAlpha((opacity + 0.08f).coerceAtMost(0.95f))
        val sidebarAlpha = formatAlpha((opacity + 0.12f).coerceAtMost(0.96f))

        return """
            :root {
                --kinh-bg: #0C101B;
                --kinh-glass: rgba(22, 29, 48, $bubbleAlpha);
                --kinh-glass-input: rgba(18, 24, 42, $inputAlpha);
                --kinh-sidebar: rgba(13, 17, 30, $sidebarAlpha);
                --kinh-border: rgba(100, 181, 246, 0.45);
                --kinh-text: #EDF4FF;
                color-scheme: dark !important;
            }

            html, body {
                background-color: #0C101B !important;
                background-image:
                    radial-gradient(circle at 20% 15%, rgba(100, 181, 246, 0.16) 0%, transparent 48%),
                    radial-gradient(circle at 82% 78%, rgba(255, 122, 0, 0.12) 0%, transparent 46%) !important;
                color: var(--kinh-text) !important;
                max-width: 100vw !important;
                overflow-x: hidden !important;
            }

            bard-app, chat-app, chat-window, main,
            mat-sidenav-container, .mat-drawer-container,
            mat-sidenav-content, .mat-drawer-content,
            .content-container, .chat-history, infinite-scroller,
            .bottom-container, input-area-v2, .input-area-container {
                background-color: transparent !important;
                color: var(--kinh-text) !important;
                box-sizing: border-box !important;
            }

            header, bard-header, top-bar-actions, .top-bar {
                background-color: rgba(13, 17, 30, $sidebarAlpha) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border-bottom: 1px solid rgba(100, 181, 246, 0.35) !important;
            }

            mat-sidenav, bard-sidenav, side-navigation-content,
            .mat-drawer, .mat-drawer-inner-container {
                background-color: var(--kinh-sidebar) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                color: var(--kinh-text) !important;
            }

            user-query .query-content,
            user-query-content,
            .user-query-bubble-with-background,
            model-response .response-container-content,
            .response-container,
            structured-content-container,
            response-container {
                background-color: var(--kinh-glass) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid var(--kinh-border) !important;
                border-radius: 18px !important;
                box-shadow: 0 6px 20px rgba(0, 0, 0, 0.50) !important;
                box-sizing: border-box !important;
                color: var(--kinh-text) !important;
            }

            .text-input-field,
            input-container .input-area,
            input-area-v2 .input-area,
            .input-area-container .input-area,
            fieldset.input-area {
                background-color: var(--kinh-glass-input) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid rgba(100, 181, 246, 0.45) !important;
                border-radius: 18px !important;
                box-sizing: border-box !important;
            }

            rich-textarea, .ql-editor, textarea, [contenteditable="true"] {
                color: #F4F8FF !important;
                caret-color: #64B5F6 !important;
            }

            pre, code, .code-block, code-block {
                background-color: rgba(10, 14, 24, 0.92) !important;
                border: 1px solid rgba(100, 181, 246, 0.35) !important;
                border-radius: 12px !important;
                max-width: 100% !important;
                overflow-x: auto !important;
            }

            button, [role="button"], .mat-mdc-icon-button, mat-icon {
                opacity: 1 !important;
                visibility: visible !important;
            }

            .cdk-overlay-pane .mat-mdc-menu-panel,
            .mat-mdc-dialog-surface,
            .mdc-menu-surface {
                background-color: rgba(18, 24, 42, 0.96) !important;
                backdrop-filter: blur(12px) !important;
                -webkit-backdrop-filter: blur(12px) !important;
                border: 1px solid rgba(100, 181, 246, 0.45) !important;
                border-radius: 16px !important;
                color: #EDF4FF !important;
            }
        """.trimIndent()
    }

    fun buildInsertPromptScript(promptText: String): String {
        val quotedText = JSONObject.quote(promptText)
        return """
            (function() {
                try {
                    var text = $quotedText;
                    var editor = document.querySelector('rich-textarea .ql-editor')
                        || document.querySelector('.ql-editor[contenteditable="true"]')
                        || document.querySelector('div[contenteditable="true"][role="textbox"]')
                        || document.querySelector('div[contenteditable="true"]')
                        || document.querySelector('textarea');
                    if (!editor) {
                        return 'NOT_FOUND';
                    }
                    editor.focus();
                    if (editor.tagName && editor.tagName.toLowerCase() === 'textarea') {
                        editor.value = text;
                        editor.dispatchEvent(new Event('input', { bubbles: true }));
                        editor.dispatchEvent(new Event('change', { bubbles: true }));
                        return 'OK';
                    }
                    var selection = window.getSelection();
                    var range = document.createRange();
                    range.selectNodeContents(editor);
                    range.collapse(false);
                    selection.removeAllRanges();
                    selection.addRange(range);
                    var inserted = document.execCommand('insertText', false, text);
                    if (!inserted) {
                        editor.textContent = (editor.textContent || '') + text;
                    }
                    editor.dispatchEvent(new InputEvent('input', {
                        bubbles: true,
                        cancelable: true,
                        inputType: 'insertText',
                        data: text
                    }));
                    return 'OK';
                } catch (e) {
                    return 'ERROR:' + e.message;
                }
            })();
        """.trimIndent()
    }

    fun buildPasteImageBase64Script(base64Png: String, fileName: String): String {
        val quotedBase64 = JSONObject.quote(base64Png)
        val quotedFileName = JSONObject.quote(fileName)
        return """
            (function() {
                try {
                    var b64 = $quotedBase64;
                    var byteChars = atob(b64);
                    var byteNumbers = new Array(byteChars.length);
                    for (var i = 0; i < byteChars.length; i++) {
                        byteNumbers[i] = byteChars.charCodeAt(i);
                    }
                    var byteArray = new Uint8Array(byteNumbers);
                    var file = new File([byteArray], $quotedFileName, { type: 'image/png' });
                    var dt = new DataTransfer();
                    dt.items.add(file);

                    var editor = document.querySelector('rich-textarea .ql-editor')
                        || document.querySelector('.ql-editor[contenteditable="true"]')
                        || document.querySelector('div[contenteditable="true"][role="textbox"]')
                        || document.querySelector('div[contenteditable="true"]');

                    if (editor) {
                        editor.focus();
                        var pasteEvent = new ClipboardEvent('paste', {
                            bubbles: true,
                            cancelable: true,
                            clipboardData: dt
                        });
                        editor.dispatchEvent(pasteEvent);
                        return 'PASTED';
                    }

                    var fileInput = document.querySelector('input[type="file"]');
                    if (fileInput) {
                        fileInput.files = dt.files;
                        fileInput.dispatchEvent(new Event('change', { bubbles: true }));
                        return 'UPLOADED';
                    }
                    return 'CLIPBOARD_ONLY';
                } catch (e) {
                    return 'CLIPBOARD_ONLY';
                }
            })();
        """.trimIndent()
    }

    private fun formatAlpha(value: Float): String {
        return String.format(Locale.US, "%.2f", value.coerceIn(0.50f, 0.98f))
    }
}
