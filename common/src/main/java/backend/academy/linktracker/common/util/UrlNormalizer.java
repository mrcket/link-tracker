package backend.academy.linktracker.common.util;

import backend.academy.linktracker.common.enums.LinkType;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

@Component
public class UrlNormalizer {

    private static final Pattern URL_PATTERN = Pattern.compile(
        "^(https?://)?([\\w.-]+)(\\.[a-z]{2,})([/\\w .-]*)*/?$",
        Pattern.CASE_INSENSITIVE
    );

    public String normalizedURL(String url){
        try{
            URI uri = new URI(url);
            return new URI(
                uri.getScheme(),
                uri.getAuthority(),
                uri.getPath(),
                null,
                null
            ).toString();
        }
        catch (URISyntaxException e){
            return url;
        }
    }

    public boolean isValidURL(String url){
        if(url == null || url.isBlank()){
            return false;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false;
        }
        if (detectType(url) == LinkType.UNKNOWN){
            return false;
        }
        try{
            new URI(url);
            return URL_PATTERN.matcher(url).matches();
        }
        catch (URISyntaxException e){
            return false;
        }
    }

    public LinkType detectType(String url){
        if (url.contains("github")) {
            return LinkType.GITHUB;
        }
        if (url.contains("stackoverflow")){
            return LinkType.STACKOVERFLOW;
        }
        return LinkType.UNKNOWN;
    }

}
