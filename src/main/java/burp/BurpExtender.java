package burp;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import com.tdou.burptoolkit.bootstrap.ToolkitExtension;

public class BurpExtender implements BurpExtension
{
    private final ToolkitExtension delegate = new ToolkitExtension();

    @Override
    public void initialize(MontoyaApi api)
    {
        delegate.initialize(api);
    }
}
