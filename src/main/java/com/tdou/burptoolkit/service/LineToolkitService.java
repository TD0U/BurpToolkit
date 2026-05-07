package com.tdou.burptoolkit.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class LineToolkitService
{
    public String dedupePreserveOrder(String input)
    {
        return joinLines(new ArrayList<String>(new LinkedHashSet<String>(readLines(input, false))));
    }

    public String dedupeAndSort(String input)
    {
        Set<String> unique = new LinkedHashSet<String>(readLines(input, false));
        List<String> sorted = new ArrayList<String>(unique);
        Collections.sort(sorted, String.CASE_INSENSITIVE_ORDER);
        return joinLines(sorted);
    }

    public String removeBlankLines(String input)
    {
        return joinLines(readLines(input, false));
    }

    public String trimEachLine(String input)
    {
        List<String> lines = readLines(input, true);
        return joinLines(lines);
    }

    public String splitByLiteral(String input, String literal)
    {
        String delimiter = normalizeDelimiter(literal);
        if (delimiter.isEmpty())
        {
            throw new IllegalArgumentException("分隔符不能为空");
        }

        String normalized = normalizeLineEndings(input);
        String[] pieces = normalized.split(java.util.regex.Pattern.quote(delimiter));
        List<String> lines = new ArrayList<String>();
        for (int i = 0; i < pieces.length; i++)
        {
            String piece = pieces[i].trim();
            if (!piece.isEmpty())
            {
                lines.add(piece);
            }
        }
        return joinLines(lines);
    }

    public String commaToLines(String input)
    {
        return splitByLiteral(input, ",");
    }

    public String hashToLines(String input)
    {
        return splitByLiteral(input, "#");
    }

    public String semicolonToLines(String input)
    {
        return splitByLiteral(input, ";");
    }

    public int countNonEmptyLines(String input)
    {
        return readLines(input, false).size();
    }

    private List<String> readLines(String input, boolean keepBlankAfterTrim)
    {
        String normalized = normalizeLineEndings(input);
        String[] rawLines = normalized.split("\n", -1);
        List<String> lines = new ArrayList<String>();
        for (int i = 0; i < rawLines.length; i++)
        {
            String value = rawLines[i].trim();
            if (keepBlankAfterTrim || !value.isEmpty())
            {
                lines.add(value);
            }
        }
        return lines;
    }

    private String joinLines(List<String> lines)
    {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++)
        {
            if (i > 0)
            {
                builder.append('\n');
            }
            builder.append(lines.get(i));
        }
        return builder.toString();
    }

    private String normalizeLineEndings(String input)
    {
        return input == null ? "" : input.replace("\r\n", "\n").replace('\r', '\n');
    }

    private String normalizeDelimiter(String input)
    {
        if (input == null)
        {
            return "";
        }

        return input
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}
