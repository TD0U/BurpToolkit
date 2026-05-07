package com.tdou.burptoolkit.service;

public final class JsonFormatService
{
    private final UnicodeCodecService unicodeCodecService = new UnicodeCodecService();

    public String prettyPrint(String input, boolean decodeUnicodeEscapes)
    {
        if (input == null)
        {
            return "";
        }

        String trimmed = input.trim();
        if (trimmed.isEmpty())
        {
            return "";
        }
        if (!looksLikeJson(trimmed))
        {
            throw new IllegalArgumentException("Input is not a JSON object or array");
        }

        StringBuilder builder = new StringBuilder(trimmed.length() + 32);
        boolean inString = false;
        boolean escaping = false;
        int indent = 0;

        for (int i = 0; i < trimmed.length(); i++)
        {
            char current = trimmed.charAt(i);

            if (escaping)
            {
                builder.append(current);
                escaping = false;
                continue;
            }

            if (current == '\\' && inString)
            {
                builder.append(current);
                escaping = true;
                continue;
            }

            if (current == '"')
            {
                inString = !inString;
                builder.append(current);
                continue;
            }

            if (inString)
            {
                builder.append(current);
                continue;
            }

            switch (current)
            {
                case '{':
                case '[':
                    builder.append(current).append('\n');
                    indent++;
                    appendIndent(builder, indent);
                    break;
                case '}':
                case ']':
                    builder.append('\n');
                    indent = Math.max(0, indent - 1);
                    appendIndent(builder, indent);
                    builder.append(current);
                    break;
                case ',':
                    builder.append(current).append('\n');
                    appendIndent(builder, indent);
                    break;
                case ':':
                    builder.append(": ");
                    break;
                default:
                    if (!Character.isWhitespace(current))
                    {
                        builder.append(current);
                    }
                    break;
            }
        }

        String output = builder.toString();
        return decodeUnicodeEscapes ? unicodeCodecService.decodeRepeatedly(output) : output;
    }

    private boolean looksLikeJson(String value)
    {
        return (value.startsWith("{") && value.endsWith("}"))
                || (value.startsWith("[") && value.endsWith("]"));
    }

    private void appendIndent(StringBuilder builder, int indent)
    {
        for (int i = 0; i < indent; i++)
        {
            builder.append("  ");
        }
    }
}
