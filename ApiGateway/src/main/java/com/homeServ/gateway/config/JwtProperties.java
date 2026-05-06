package com.homeServ.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;
    private String issuer;
    private String audience;
    private List<String> excludedPaths;

    public String getSecret()                         { return secret; }
    public void setSecret(String secret)              { this.secret = secret; }

    public String getIssuer()                         { return issuer; }
    public void setIssuer(String issuer)              { this.issuer = issuer; }

    public String getAudience()                       { return audience; }
    public void setAudience(String audience)          { this.audience = audience; }

    public List<String> getExcludedPaths()            { return excludedPaths; }
    public void setExcludedPaths(List<String> paths)  { this.excludedPaths = paths; }
}