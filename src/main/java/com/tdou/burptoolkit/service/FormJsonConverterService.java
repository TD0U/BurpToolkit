package com.tdou.burptoolkit.service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FormJsonConverterService
{
    private final JsonFormatService jsonFormatService = new JsonFormatService();
    private final UnicodeCodecService unicodeCodecService = new UnicodeCodecService();

    public String convert(String input)
    {
        if (input == null || input.trim().isEmpty())
        {
            return "";
        }

        String trimmed = input.trim();
        return looksLikeJson(trimmed) ? jsonToForm(trimmed) : formToJson(trimmed);
    }

    public String formToJson(String form)
    {
        String[] pairs = form.split("&");
        StringBuilder rawJson = new StringBuilder();
        rawJson.append('{');

        for (int i = 0; i < pairs.length; i++)
        {
            String pair = pairs[i];
            String[] keyValue = pair.split("=", 2);
            String key = urlDecode(keyValue[0]);
            String value = keyValue.length > 1 ? urlDecode(keyValue[1]) : "";

            if (i > 0)
            {
                rawJson.append(',');
            }
            rawJson.append('"')
                    .append(escapeJson(key))
                    .append('"')
                    .append(':')
                    .append('"')
                    .append(escapeJson(value))
                    .append('"');
        }

        rawJson.append('}');
        return jsonFormatService.prettyPrint(rawJson.toString(), true);
    }

    public String jsonToForm(String json)
    {
        String normalized = unicodeCodecService.decodeRepeatedly(json.trim());
        if (!normalized.startsWith("{") || !normalized.endsWith("}"))
        {
            throw new IllegalArgumentException("Only flat JSON objects can be converted to form data");
        }

        Map<String, String> values = parseFlatJsonObject(normalized);
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : values.entrySet())
        {
            if (!first)
            {
                builder.append('&');
            }
            first = false;
            builder.append(urlEncode(entry.getKey()))
                    .append('=')
                    .append(urlEncode(entry.getValue()));
        }
        return builder.toString();
    }

    private Map<String, String> parseFlatJsonObject(String json)
    {
        Map<String, String> values = new LinkedHashMap<>();
        int index = 1;
        while (index < json.length() - 1)
        {
            index = skipWhitespace(json, index);
            if (index >= json.length() - 1)
            {
                break;
            }
            if (json.charAt(index) != '"')
            {
                throw new IllegalArgumentException("Only quoted string keys are supported");
            }

            int keyEnd = findStringEnd(json, index + 1);
            String key = unescapeJson(json.substring(index + 1, keyEnd));
            index = skipWhitespace(json, keyEnd + 1);
            if (json.charAt(index) != ':')
            {
                throw new IllegalArgumentException("Malformed JSON object");
            }

            index = skipWhitespace(json, index + 1);
            String value;
            if (json.charAt(index) == '"')
            {
                int valueEnd = findStringEnd(json, index + 1);
                value = unescapeJson(json.substring(index + 1, valueEnd));
                index = valueEnd + 1;
            }
            else
            {
                int valueEnd = index;
                while (valueEnd < json.length() - 1 && json.charAt(valueEnd) != ',')
                {
                    valueEnd++;
                }
                value = json.substring(index, valueEnd).trim();
                index = valueEnd;
            }

            values.put(key, value);
            index = skipWhitespace(json, index);
            if (index < json.length() - 1 && json.charAt(index) == ',')
            {
                index++;
            }
        }
        return values;
    }

    private int findStringEnd(String json, int start)
    {
        boolean escaping = false;
        for (int index = start; index < json.length(); index++)
        {
            char current = json.charAt(index);
            if (escaping)
            {
                escaping = false;
                continue;
            }
            if (current == '\\')
            {
                escaping = true;
                continue;
            }
            if (current == '"')
            {
                return index;
            }
        }
        throw new IllegalArgumentException("Unterminated JSON string");
    }

    private int skipWhitespace(String value, int index)
    {
        int current = index;
        while (current < value.length() && Character.isWhitespace(value.charAt(current)))
        {
            current++;
        }
        return current;
    }

    private boolean looksLikeJson(String value)
    {
        return value.startsWith("{") && value.endsWith("}");
    }

    private String escapeJson(String value)
    {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String unescapeJson(String value)
    {
        return unicodeCodecService.decodeRepeatedly(value);
    }

    private String urlEncode(String value)
    {
        try
        {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Failed to URL encode text", exception);
        }
    }

    private String urlDecode(String value)
    {
        try
        {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Failed to URL decode text", exception);
        }
    }
}
