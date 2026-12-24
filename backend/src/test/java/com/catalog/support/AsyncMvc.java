package com.catalog.support;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;

/**
 * Dispatches CompletableFuture-based MockMvc requests through async completion.
 */
public final class AsyncMvc {

    private AsyncMvc() {
    }

    public static ResultActions perform(MockMvc mvc, RequestBuilder builder) throws Exception {
        MvcResult pending = mvc.perform(builder).andReturn();
        return pending.getRequest().isAsyncStarted()
                ? mvc.perform(asyncDispatch(pending))
                : mvc.perform(builder);
    }
}
