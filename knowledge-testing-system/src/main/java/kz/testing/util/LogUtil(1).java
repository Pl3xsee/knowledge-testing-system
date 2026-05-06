package kz.testing.util;
import java.io.IOException; import java.util.logging.*;
public final class LogUtil {
    private static final Logger LOGGER = Logger.getLogger("KnowledgeTestingSystemV6");
    static{
        try{ FileHandler fh = new FileHandler("app.log", true); fh.setFormatter(new SimpleFormatter()); LOGGER.addHandler(fh); }
        catch(IOException e){ LOGGER.warning(e.getMessage()); }
    }
    private LogUtil(){} public static Logger getLogger(){return LOGGER;}
}
