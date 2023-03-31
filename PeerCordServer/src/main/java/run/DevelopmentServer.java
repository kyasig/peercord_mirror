package run;

import data.ServerConfig;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import servlet.ApiServlet;

import java.io.File;

import static data.ServerConfig.config;

public class DevelopmentServer {

    public static void main(String[] args) throws LifecycleException {

        ServerConfig.load();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(config.getHttpPort());
        tomcat.setHostname(config.getHostIpAddress());
        tomcat.getHost().setAppBase(config.getAppBaseDirectory());

        File docBase = new File(config.getStaticDirectory());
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
