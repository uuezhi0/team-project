package app;

import entity.Book;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.List;

public class APITitleState extends APIState {

    public List<Book> get(String title, int numRecords) {
        String url = BASE_LINK + "alma.title=\"" + title + "\"";

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                return parse(response, numRecords);

            } else {
                System.out.println("Request failed with code " + response.code());
            }
        } catch (IOException e) {
            // A network problem (no connection, timeout, ...) — handle it gracefully.
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }



}
