package run;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import servlet.ApiServlet;

import java.io.File;

public class DevelopmentServer {

    public static final String APPLICATION_BASE_DIRECTORY = "appbase";
    public static final String STATIC_DIRECTORY = "static";
    public static final String HOST_IP_ADDRESS = "127.0.0.1";
    public static final int HTTP_PORT = 8081;

    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(HTTP_PORT);
        tomcat.setHostname(HOST_IP_ADDRESS);
        tomcat.getHost().setAppBase(APPLICATION_BASE_DIRECTORY);

        File docBase = new File(STATIC_DIRECTORY);
        if (!(docBase.exists() || docBase.mkdir())) System.out.println("Failed to find/create static directory");

        Context context = tomcat.addContext("", docBase.getAbsolutePath());

        String userServletClass = ApiServlet.class.getSimpleName();
        Tomcat.addServlet(context, userServletClass, new ApiServlet());
        context.addServletMappingDecoded("/api/*", userServletClass);

        tomcat.start();
        tomcat.getConnector();
        tomcat.getServer().await();

    }
}
