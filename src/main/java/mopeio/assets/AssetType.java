package mopeio.assets;

import java.util.Locale;

/** Coarse asset classification by file extension. */
public enum AssetType {
    HTML, SCRIPT, STYLE, IMAGE, AUDIO, FONT, DATA, OTHER;

    public static AssetType of(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        int q = p.indexOf('?'); if (q >= 0) p = p.substring(0, q);
        String ext = p.substring(p.lastIndexOf('.') + 1);
        return switch (ext) {
            case "html", "htm" -> HTML;
            case "js", "mjs" -> SCRIPT;
            case "css" -> STYLE;
            case "png", "jpg", "jpeg", "gif", "svg", "webp", "ico" -> IMAGE;
            case "mp3", "ogg", "wav" -> AUDIO;
            case "woff", "woff2", "ttf", "otf" -> FONT;
            case "json", "xml", "txt" -> DATA;
            default -> OTHER;
        };
    }

    public String mime(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        String ext = p.substring(p.lastIndexOf('.') + 1);
        return switch (ext) {
            case "html", "htm" -> "text/html; charset=utf-8";
            case "js", "mjs" -> "text/javascript";
            case "css" -> "text/css";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "gif" -> "image/gif";
            case "svg" -> "image/svg+xml";
            case "webp" -> "image/webp";
            case "ico" -> "image/x-icon";
            case "mp3" -> "audio/mpeg";
            case "ogg" -> "audio/ogg";
            case "wav" -> "audio/wav";
            case "woff" -> "font/woff";
            case "woff2" -> "font/woff2";
            case "ttf" -> "font/ttf";
            case "json" -> "application/json";
            case "txt" -> "text/plain";
            default -> "application/octet-stream";
        };
    }
}
