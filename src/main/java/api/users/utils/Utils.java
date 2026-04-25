package api.users.utils;

import api.users.models.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class Utils {

    public static List<String> filterErrors(List<User> users, Map<String, String> params) {
        List<String> out = new ArrayList<>();
        if (params.containsKey("age")) {
            int want = Integer.parseInt(params.get("age"));
            for (User u : users) {
                if (u.getAge() != want) {
                    out.add("age " + u.getName() + ": expected " + want + ", actual " + u.getAge());
                }
            }
        }
        if (params.containsKey("gender")) {
            String want = params.get("gender");
            for (User u : users) {
                if (!want.equals(u.getGender())) {
                    out.add("gender " + u.getName() + ": expected " + want + ", actual " + u.getGender());
                }
            }
        }
        return out;
    }

    public static String sortError(List<User> users, Map<String, String> params) {
        if (!params.containsKey("sortBy") || !"age".equals(params.get("sortBy"))) {
            return null;
        }
        List<Integer> ages = users.stream().map(User::getAge).toList();
        List<Integer> sorted = new ArrayList<>(ages);
        String order = params.getOrDefault("order", "asc");
        if ("desc".equals(order)) {
            sorted.sort(Collections.reverseOrder());
        } else {
            Collections.sort(sorted);
        }
        if (ages.equals(sorted)) {
            return null;
        }
        return "sort (" + order + "): " + ages + " vs " + sorted;
    }
}
