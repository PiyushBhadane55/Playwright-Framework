package tests;

import java.util.HashMap;
import java.util.List;

import config.ConfigManager;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;

public class APITest {
    @Test(groups = {"sanity", "regression", "api"})
    public void e2eApiTest() {
        ConfigManager config = ConfigManager.getInstance();
        String apiBaseUrl = config.apiBaseUrl();

        //login
        HashMap<Object, Object> loginPayload = new HashMap<>();  //key value
        loginPayload.put("email", config.userEmail());
        loginPayload.put("password", config.userPassword());

        try (Playwright playwright = Playwright.create()) {
            APIRequestContext apiRequest = playwright.request().newContext();
            try {
                APIResponse loginResponse = apiRequest.post(apiBaseUrl + "/api/auth/login",
                        RequestOptions.create().setData(loginPayload));
                Assert.assertTrue(loginResponse.ok());
                System.out.println(loginResponse.text());

                String token = JsonPath.read(loginResponse.text(), "$.token");
                System.out.println("Login Success::: " + token);

                //Create Event
                HashMap<Object, Object> createEventPayload = new HashMap<>();
                createEventPayload.put("title", "Api Test Event 2");
                createEventPayload.put("description", "Api Test Event");
                createEventPayload.put("category", "Conference");
                createEventPayload.put("venue", "Home");
                createEventPayload.put("city", "Nashik");
                createEventPayload.put("eventDate", "2027-01-31T16:41:00.000Z");
                createEventPayload.put("price", 1000);
                createEventPayload.put("totalSeats", 10000);
                APIResponse eventResponse = apiRequest.post(apiBaseUrl + "/api/events",
                        RequestOptions.create().setHeader("Authorization", "Bearer " + token)
                                .setData(createEventPayload));
                Assert.assertTrue(eventResponse.ok(), "Create Event API failed (HTTP "
                        + eventResponse.status() + "): " + eventResponse.text());
                int eventID = JsonPath.read(eventResponse.text(), "$.data.id");
                System.out.println("Event ID::: " + eventID);

                //get event
                APIResponse retrieveEvent = apiRequest.get(apiBaseUrl + "/api/events",
                        RequestOptions.create().setQueryParam("page", "1").setQueryParam("limit", "12")
                                .setHeader("Authorization", "Bearer " + token));
                Assert.assertTrue(retrieveEvent.ok(), "Retrived Events");
                System.out.println(retrieveEvent.text());
                List<Integer> allEventIds = JsonPath.read(retrieveEvent.text(), "$.data[*].id");
                Assert.assertTrue(allEventIds.contains(eventID), "Created event should appear");

                //delete event
                APIResponse deleteResponse = apiRequest.delete(apiBaseUrl + "/api/events/" + eventID,
                        RequestOptions.create().setHeader("Authorization", "Bearer " + token));
                Assert.assertTrue(deleteResponse.ok());

                //Verify Deletion is success
                APIResponse verifyRes = apiRequest.get(apiBaseUrl + "/api/events",
                        RequestOptions.create()
                                .setHeader("Authorization", "Bearer " + token)
                                .setQueryParam("page", "1")
                                .setQueryParam("limit", "12"));
                Assert.assertTrue(verifyRes.ok(), "Post delelted event");

                List<Integer> idsAfterDelete = JsonPath.read(verifyRes.text(), "$.data[*].id");
                Assert.assertFalse(idsAfterDelete.contains(eventID),
                        "Deleted event should no longer appear");
                System.out.println("Delete");
            } finally {
                apiRequest.dispose();
            }
        }
    }
}
    
