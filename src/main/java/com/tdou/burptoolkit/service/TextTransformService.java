package com.tdou.burptoolkit.service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Base64;

public final class TextTransformService
{
    public String urlEncode(String input, Charset charset)
    {
        try
        {
            return URLEncoder.encode(normalize(input), charset.name());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Failed to URL encode text", exception);
        }
    }

    public String urlDecode(String input, Charset charset)
    {
        try
        {
            return URLDecoder.decode(normalize(input), charset.name());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Failed to URL decode text", exception);
        }
    }

    public String base64Encode(String input, Charset charset)
    {
        return Base64.getEncoder().encodeToString(normalize(input).getBytes(charset));
    }

    public String base64Decode(String input, Charset charset)
    {
        try
        {
            byte[] decoded = Base64.getDecoder().decode(normalize(input).trim());
            return new String(decoded, charset);
        }
        catch (Exception exception)
        {
            throw new IllegalArgumentException("Input is not valid Base64");
        }
    }

    private String normalize(String input)
    {
        return input == null ? "" : input;
    }
}
