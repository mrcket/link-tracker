package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.StackOverflowApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface StackOverflowApiClient {

    @GetExchange("/questions/{ids}")
    StackOverflowApiResponse getQuestion(
            @PathVariable String ids,
            @RequestParam String site,
            @RequestParam(required = false) String key,
            @RequestParam(name = "access_token", required = false) String accessToken);
}
