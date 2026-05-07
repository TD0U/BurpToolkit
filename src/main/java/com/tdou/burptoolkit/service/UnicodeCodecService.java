package com.tdou.burptoolkit.service;

public final class UnicodeCodecService
{
    public String decodeRepeatedly(String input)
    {
        if (input == null || input.isEmpty())
        {
            return "";
        }

        String current = input;
        for (int i = 0; i < 3; i++)
        {
            String decoded = decodeOnce(current);
            if (decoded.equals(current))
            {
                break;
            }
            current = decoded;
        }
        return current;
    }

    public String decodeOnce(String input)
    {
        StringBuilder builder = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++)
        {
            char current = input.charAt(i);
            if (current == '\\' && i + 1 < input.length())
            {
                char marker = input.charAt(i + 1);
                if ((marker == 'u' || marker == 'U') && i + 5 < input.length())
                {
                    String hex = input.substring(i + 2, i + 6);
                    if (isHex(hex))
                    {
                        builder.append((char) Integer.parseInt(hex, 16));
                        i += 5;
                        continue;
                    }
                }

                Character escaped = decodeEscapedChar(marker);
                if (escaped != null)
                {
                    builder.append(escaped);
                    i++;
                    continue;
                }
            }
            builder.append(current);
        }
        return builder.toString();
    }

    private boolean isHex(String value)
    {
        for (int i = 0; i < value.length(); i++)
        {
            char character = value.charAt(i);
            boolean digit = character >= '0' && character <= '9';
            boolean lower = character >= 'a' && character <= 'f';
            boolean upper = character >= 'A' && character <= 'F';
            if (!digit && !lower && !upper)
            {
                return false;
            }
        }
        return true;
    }

    private Character decodeEscapedChar(char marker)
    {
        switch (marker)
        {
            case 'n':
                return '\n';
            case 'r':
                return '\r';
            case 't':
                return '\t';
            case 'b':
                return '\b';
            case 'f':
                return '\f';
            case '\\':
                return '\\';
            case '"':
                return '"';
            case '\'':
                return '\'';
            case '/':
                return '/';
            default:
                return null;
        }
    }
}
