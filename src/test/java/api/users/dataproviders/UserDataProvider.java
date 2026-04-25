package api.users.dataproviders;

import org.testng.annotations.DataProvider;

import java.util.Map;

public class UserDataProvider {

    @DataProvider(name = "positiveData")
    public static Object[][] positiveData() {
        return new Object[][]{
                {Map.of(), 200, "testGetAllUsers_Positive"},
                {Map.of("age", "30"), 200, "testFilterByAge_Positive"},
                {Map.of("gender", "male"), 200, "testFilterByGender_Positive"},
                {Map.of("age", "30", "gender", "male"), 200, "testFilterByAgeAndGender_Positive"},
                {Map.of("sortBy", "age", "order", "asc"), 200, "testSortUsersByAgeAsc_Positive"},
                {Map.of("sortBy", "age", "order", "desc"), 200, "testSortUsersByAgeDesc_Positive"},
        };
    }

    @DataProvider(name = "negativeData")
    public static Object[][] negativeData() {
        return new Object[][]{
                {Map.of("age", "-1"), 400, "testInvalidAge_Negative"},
                {Map.of("gender", "unknown"), 422, "testInvalidGender_Negative"},
                {Map.of("sortBy", "invalid"), 400, "testInvalidSortField_Negative"},
                {Map.of("error", "trigger500"), 500, "testInternalServerError_Negative"},
        };
    }
}
