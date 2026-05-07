package com.tdou.burptoolkit.service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public final class MessageRenderService
{
    private final UnicodeCodecService unicodeCodecService = new UnicodeCodecService();
    private final JsonFormatService jsonFormatService = new JsonFormatService();

    public String render(String message, String contentType)
    {
        if (message == null || message.isEmpty())
        {
            return "";
        }

        MessageParts parts = splitMessage(message);
        if (parts.body.isEmpty())
        {
            return unicodeCodecService.decodeRepeatedly(message);
        }

        String renderedBody = renderBody(parts.body, contentType, RenderMode.AUTO_DECODE);
        return parts.headers + parts.separator + renderedBody;
    }

    public String render(byte[] messageBytes, String contentType, Charset charset)
    {
        return render(messageBytes, contentType, charset, RenderMode.AUTO_DECODE);
    }

    public String render(byte[] messageBytes, String contentType, Charset charset, RenderMode renderMode)
    {
        if (messageBytes == null || messageBytes.length == 0)
        {
            return "";
        }

        MessageByteParts parts = splitMessage(messageBytes);
        if (parts.body.length == 0)
        {
            return unicodeCodecService.decodeRepeatedly(new String(messageBytes, charset));
        }

        String headers = new String(parts.headers, StandardCharsets.ISO_8859_1);
        String body = new String(parts.body, charset);
        String renderedBody = renderBody(body, contentType, renderMode);
        return headers + parts.separator + renderedBody;
    }

    public String extractContentType(byte[] messageBytes)
    {
        if (messageBytes == null || messageBytes.length == 0)
        {
            return null;
        }

        MessageByteParts parts = splitMessage(messageBytes);
        if (parts.headers.length == 0)
        {
            return null;
        }

        String headers = new String(parts.headers, StandardCharsets.ISO_8859_1);
        String[] lines = headers.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++)
        {
            String line = lines[i];
            int separatorIndex = line.indexOf(':');
            if (separatorIndex <= 0)
            {
                continue;
            }

            String name = line.substring(0, separatorIndex).trim();
            if ("content-type".equalsIgnoreCase(name))
            {
                return line.substring(separatorIndex + 1).trim();
            }
        }
        return null;
    }

    public boolean isLikelyTextual(String contentType)
    {
        if (contentType == null || contentType.trim().isEmpty())
        {
            return true;
        }

        String normalized = contentType.toLowerCase();
        if (normalized.contains("image/"))
        {
            return false;
        }
        if (normalized.contains("font/"))
        {
            return false;
        }
        if (normalized.contains("x-protobuf"))
        {
            return false;
        }
        if (normalized.contains("application/octet-stream"))
        {
            return false;
        }
        return !normalized.contains("text/css");
    }

    private String renderBody(String body, String contentType, RenderMode renderMode)
    {
        if (renderMode == RenderMode.RAW)
        {
            return body;
        }

        if (renderMode == RenderMode.JSON_PRETTY)
        {
            if (looksLikeJson(contentType, body))
            {
                return jsonFormatService.prettyPrint(body, true);
            }
            return unicodeCodecService.decodeRepeatedly(body);
        }

        if (looksLikeJson(contentType, body))
        {
            return jsonFormatService.prettyPrint(body, true);
        }
        return unicodeCodecService.decodeRepeatedly(body);
    }

    private boolean looksLikeJson(String contentType, String body)
    {
        String trimmed = body.trim();
        if (contentType != null && contentType.toLowerCase().contains("json"))
        {
            return true;
        }
        return (trimmed.startsWith("{") && trimmed.endsWith("}"))
                || (trimmed.startsWith("[") && trimmed.endsWith("]"));
    }

    private MessageParts splitMessage(String message)
    {
        int delimiterIndex = message.indexOf("\r\n\r\n");
        String separator = "\r\n\r\n";
        if (delimiterIndex < 0)
        {
            delimiterIndex = message.indexOf("\n\n");
            separator = "\n\n";
        }

        if (delimiterIndex < 0)
        {
            return new MessageParts(message, "", "");
        }

        String headers = message.substring(0, delimiterIndex);
        String body = message.substring(delimiterIndex + separator.length());
        return new MessageParts(headers, separator, body);
    }

    private MessageByteParts splitMessage(byte[] messageBytes)
    {
        int delimiterIndex = indexOf(messageBytes, new byte[]{'\r', '\n', '\r', '\n'});
        String separator = "\r\n\r\n";
        int separatorLength = 4;

        if (delimiterIndex < 0)
        {
            delimiterIndex = indexOf(messageBytes, new byte[]{'\n', '\n'});
            separator = "\n\n";
            separatorLength = 2;
        }

        if (delimiterIndex < 0)
        {
            return new MessageByteParts(messageBytes, "", new byte[0]);
        }

        byte[] headers = new byte[delimiterIndex];
        System.arraycopy(messageBytes, 0, headers, 0, delimiterIndex);

        int bodyStart = delimiterIndex + separatorLength;
        byte[] body = new byte[Math.max(0, messageBytes.length - bodyStart)];
        if (body.length > 0)
        {
            System.arraycopy(messageBytes, bodyStart, body, 0, body.length);
        }

        return new MessageByteParts(headers, separator, body);
    }

    private int indexOf(byte[] data, byte[] target)
    {
        if (data.length < target.length)
        {
            return -1;
        }

        for (int i = 0; i <= data.length - target.length; i++)
        {
            boolean matched = true;
            for (int j = 0; j < target.length; j++)
            {
                if (data[i + j] != target[j])
                {
                    matched = false;
                    break;
                }
            }
            if (matched)
            {
                return i;
            }
        }
        return -1;
    }

    private static final class MessageParts
    {
        private final String headers;
        private final String separator;
        private final String body;

        private MessageParts(String headers, String separator, String body)
        {
            this.headers = headers;
            this.separator = separator;
            this.body = body;
        }
    }

    private static final class MessageByteParts
    {
        private final byte[] headers;
        private final String separator;
        private final byte[] body;

        private MessageByteParts(byte[] headers, String separator, byte[] body)
        {
            this.headers = headers;
            this.separator = separator;
            this.body = body;
        }
    }

    public enum RenderMode
    {
        RAW("原文"),
        AUTO_DECODE("自动转码"),
        JSON_PRETTY("JSON 格式化");

        private final String displayName;

        RenderMode(String displayName)
        {
            this.displayName = displayName;
        }

        public String displayName()
        {
            return displayName;
        }

        @Override
        public String toString()
        {
            return displayName;
        }
    }
}
