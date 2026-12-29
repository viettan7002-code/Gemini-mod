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

                    function tagDynamicElements() {
                        var selectors = [
                            'user-query',
                            'model-response',
                            'message-content',
                            '.conversation-container',
                            '.response-container',
                            '.input-area-container',
                            'input-container',
                            'mat-sidenav',
                            'bard-sidenav',
                            'side-navigation-content'
                        ];
                        for (var i = 0; i < selectors.length; i++) {
                            var nodes = document.querySelectorAll(selectors[i]);
                            for (var j = 0; j < nodes.length; j++) {
                                if (!nodes[j].hasAttribute('data-kinh-styled')) {
                                    nodes[j].setAttribute('data-kinh-styled', '1');
                                }
                            }
                        }
                    }

                    applyStyle();
                    tagDynamicElements();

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
                            tagDynamicElements();
                        }, 180);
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
        val inputAlpha = formatAlpha((opacity + 0.08f).coerceAtMost(0.96f))
        val sidebarAlpha = formatAlpha((opacity + 0.10f).coerceAtMost(0.96f))

        return """
            :root, body, html, bard-app, chat-app, main, .chat-window, .main-content {
                --kinh-bg: #2B2E33;
                --kinh-glass: rgba(50, 54, 60, $bubbleAlpha);
                --kinh-glass-strong: rgba(45, 49, 55, $inputAlpha);
                --kinh-sidebar: rgba(38, 41, 46, $sidebarAlpha);
                --kinh-border: rgba(255, 122, 0, 0.55);
                --kinh-border-soft: rgba(255, 122, 0, 0.35);
                --kinh-text: #F2F4F7;
                --kinh-muted: #C2C9D2;
                color-scheme: dark !important;
            }

            html, body {
                background-color: #2B2E33 !important;
                background-image:
                    radial-gradient(circle at 15% 10%, rgba(255, 122, 0, 0.13) 0%, transparent 45%),
                    radial-gradient(circle at 88% 85%, rgba(255, 145, 50, 0.10) 0%, transparent 48%),
                    linear-gradient(145deg, #2E3238 0%, #26292E 100%) !important;
                background-attachment: fixed !important;
                color: var(--kinh-text) !important;
            }

            bard-app, chat-app, chat-window, main, .content-container, .chat-history,
            infinite-scroller, .bottom-container, input-area-v2, .input-area-container {
                background-color: transparent !important;
                color: var(--kinh-text) !important;
            }

            header, bard-header, top-bar-actions, .top-bar, .desktop-ogb-buffer {
                background: rgba(43, 46, 51, $sidebarAlpha) !important;
                backdrop-filter: blur(14px) saturate(130%) !important;
                -webkit-backdrop-filter: blur(14px) saturate(130%) !important;
                border-bottom: 1px solid rgba(255, 122, 0, 0.32) !important;
            }

            mat-sidenav, bard-sidenav, side-navigation-content, .sidenav-with-history-container,
            .mat-drawer, .mat-drawer-inner-container, [role="navigation"] {
                background: var(--kinh-sidebar) !important;
                backdrop-filter: blur(16px) saturate(135%) !important;
                -webkit-backdrop-filter: blur(16px) saturate(135%) !important;
                border-right: 1px solid var(--kinh-border) !important;
                box-shadow: 6px 0 22px rgba(10, 12, 16, 0.55) !important;
                color: var(--kinh-text) !important;
            }

            user-query .query-content,
            user-query-content,
            .user-query-bubble-with-background,
            .query-text,
            model-response .response-container-content,
            .response-container,
            .model-response-text,
            structured-content-container,
            response-container {
                background: var(--kinh-glass) !important;
                backdrop-filter: blur(14px) saturate(130%) !important;
                -webkit-backdrop-filter: blur(14px) saturate(130%) !important;
                border: 1px solid var(--kinh-border) !important;
                border-radius: 18px !important;
                box-shadow:
                    -4px -4px 12px rgba(255, 255, 255, 0.05),
                    6px 8px 18px rgba(12, 14, 18, 0.58),
                    inset 0 1px 0 rgba(255, 255, 255, 0.08) !important;
                color: var(--kinh-text) !important;
            }

            user-query .query-content,
            .user-query-bubble-with-background {
                border-color: rgba(255, 122, 0, 0.68) !important;
                padding: 12px 16px !important;
            }

            model-response .response-container-content,
            .response-container {
                padding: 14px 16px !important;
                margin-top: 8px !important;
                margin-bottom: 10px !important;
            }

            .text-input-field,
            input-container .input-area,
            input-area-v2 .input-area,
            .input-area-container .input-area,
            fieldset.input-area,
            .prompt-input-container {
                background: var(--kinh-glass-strong) !important;
                backdrop-filter: blur(16px) saturate(140%) !important;
                -webkit-backdrop-filter: blur(16px) saturate(140%) !important;
                border: 1px solid rgba(255, 122, 0, 0.65) !important;
                border-radius: 18px !important;
                box-shadow:
                    -4px -4px 12px rgba(255, 255, 255, 0.06),
                    6px 8px 20px rgba(10, 12, 16, 0.65),
                    0 0 14px rgba(255, 122, 0, 0.16) !important;
            }

            rich-textarea, .ql-editor, textarea, [contenteditable="true"] {
                color: #F8FAFC !important;
                caret-color: #FF7A00 !important;
            }

            .ql-editor.ql-blank::before,
            textarea::placeholder {
                color: rgba(212, 218, 226, 0.72) !important;
            }

            pre, code, .code-block, code-block {
                background: rgba(24, 27, 32, 0.90) !important;
                border: 1px solid rgba(255, 122, 0, 0.32) !important;
                border-radius: 12px !important;
                color: #F5F7FA !important;
            }

            p, span, li, h1, h2, h3, h4, strong, td, th, label {
                color: inherit;
            }

            a {
                color: #FF9A3D !important;
            }

            /* Keep native Gemini buttons, icons, menus, model picker, mic & upload crystal clear */
            button, [role="button"], .mat-mdc-icon-button, .mdc-icon-button,
            mat-icon, .google-symbols, .material-symbols-outlined {
                opacity: 1 !important;
                visibility: visible !important;
                color: #F3F5F8 !important;
            }

            button[aria-label*="Send"], button[aria-label*="Gửi"],
            .send-button, button.submit {
                background: linear-gradient(135deg, #FF7A00, #FF9A3D) !important;
                color: #1A1C20 !important;
                border-radius: 50% !important;
                box-shadow: 0 3px 12px rgba(255, 122, 0, 0.42) !important;
            }

            button[aria-label*="Send"] mat-icon,
            button[aria-label*="Gửi"] mat-icon,
            .send-button mat-icon {
                color: #1A1C20 !important;
            }

            .cdk-overlay-pane .mat-mdc-menu-panel,
            .mat-mdc-dialog-surface,
            .mdc-menu-surface {
                background: rgba(42, 46, 52, 0.95) !important;
                backdrop-filter: blur(14px) !important;
                -webkit-backdrop-filter: blur(14px) !important;
                border: 1px solid rgba(255, 122, 0, 0.55) !important;
                border-radius: 16px !important;
                color: #F3F5F8 !important;
            }
        """.trimIndent()
    }

    private fun buildCosmicGlassCss(opacity: Float): String {
        val bubbleAlpha = formatAlpha(opacity)
        val inputAlpha = formatAlpha((opacity + 0.07f).coerceAtMost(0.96f))
        val sidebarAlpha = formatAlpha((opacity + 0.10f).coerceAtMost(0.96f))

        return """
            :root, body, html, bard-app, chat-app, main {
                --kinh-bg: #0C101B;
                --kinh-glass: rgba(22, 29, 48, $bubbleAlpha);
                --kinh-glass-strong: rgba(18, 24, 42, $inputAlpha);
                --kinh-sidebar: rgba(13, 17, 30, $sidebarAlpha);
                --kinh-border: rgba(100, 181, 246, 0.50);
                --kinh-text: #EDF4FF;
                color-scheme: dark !important;
            }

            html, body {
                background-color: #0C101B !important;
                background-image:
                    radial-gradient(circle at 20% 15%, rgba(100, 181, 246, 0.18) 0%, transparent 48%),
                    radial-gradient(circle at 82% 78%, rgba(255, 122, 0, 0.14) 0%, transparent 46%),
                    linear-gradient(155deg, #0D1221 0%, #090C14 100%) !important;
                background-attachment: fixed !important;
                color: var(--kinh-text) !important;
            }

            bard-app, chat-app, chat-window, main, .content-container, .chat-history,
            infinite-scroller, .bottom-container, input-area-v2, .input-area-container {
                background-color: transparent !important;
                color: var(--kinh-text) !important;
            }

            header, bard-header, top-bar-actions, .top-bar {
                background: rgba(13, 17, 30, $sidebarAlpha) !important;
                backdrop-filter: blur(16px) !important;
                -webkit-backdrop-filter: blur(16px) !important;
                border-bottom: 1px solid rgba(100, 181, 246, 0.35) !important;
            }

            mat-sidenav, bard-sidenav, side-navigation-content, .mat-drawer, .mat-drawer-inner-container {
                background: var(--kinh-sidebar) !important;
                backdrop-filter: blur(18px) !important;
                -webkit-backdrop-filter: blur(18px) !important;
                border-right: 1px solid var(--kinh-border) !important;
                color: var(--kinh-text) !important;
            }

            user-query .query-content,
            user-query-content,
            .user-query-bubble-with-background,
            model-response .response-container-content,
            .response-container,
            structured-content-container,
            response-container {
                background: var(--kinh-glass) !important;
                backdrop-filter: blur(16px) saturate(150%) !important;
                -webkit-backdrop-filter: blur(16px) saturate(150%) !important;
                border: 1px solid var(--kinh-border) !important;
                border-radius: 18px !important;
                box-shadow:
                    0 8px 24px rgba(0, 0, 0, 0.55),
                    inset 0 1px 0 rgba(255, 255, 255, 0.12) !important;
                color: var(--kinh-text) !important;
            }

            .text-input-field,
            input-container .input-area,
            input-area-v2 .input-area,
            .input-area-container .input-area,
            fieldset.input-area {
                background: var(--kinh-glass-strong) !important;
                backdrop-filter: blur(18px) saturate(155%) !important;
                -webkit-backdrop-filter: blur(18px) saturate(155%) !important;
                border: 1px solid rgba(100, 181, 246, 0.60) !important;
                border-radius: 18px !important;
                box-shadow: 0 8px 24px rgba(0, 0, 0, 0.62), 0 0 18px rgba(100, 181, 246, 0.18) !important;
            }

            rich-textarea, .ql-editor, textarea, [contenteditable="true"] {
                color: #F4F8FF !important;
                caret-color: #64B5F6 !important;
            }

            pre, code, .code-block, code-block {
                background: rgba(10, 14, 24, 0.92) !important;
                border: 1px solid rgba(100, 181, 246, 0.35) !important;
                border-radius: 12px !important;
            }

            button, [role="button"], .mat-mdc-icon-button, mat-icon {
                opacity: 1 !important;
                visibility: visible !important;
                color: #EDF4FF !important;
            }

            .cdk-overlay-pane .mat-mdc-menu-panel,
            .mat-mdc-dialog-surface,
            .mdc-menu-surface {
                background: rgba(18, 24, 42, 0.95) !important;
                backdrop-filter: blur(16px) !important;
                -webkit-backdrop-filter: blur(16px) !important;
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
