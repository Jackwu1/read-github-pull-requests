package com.github.hcsp.http;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;


import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class Crawler {
    public static class GitHubPullRequest {
        // Pull request的编号
        int number;
        // Pull request的标题
        String title;
        // Pull request的作者的 GitHub 用户名
        String author;

        GitHubPullRequest(int number, String title, String author) {
            this.number = number;
            this.title = title;
            this.author = author;
        }

        // 对应 json 里的 user
        static class User {
            String login;
        }
        User user;

        @Override
        public String toString() {
            return "GitHubPullRequest{" +
                    "number=" + number +
                    ", title='" + title + '\'' +
                    ", author='" + author + '\'' +
                    ", user=" + user +
                    '}';
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }
    }

    // 给定一个仓库名，例如"golang/go"，或者"gradle/gradle"，返回第一页的Pull request信息
    public static List<GitHubPullRequest> getFirstPageOfPullRequests(String repo) throws IOException {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        String url = "https://api.github.com/repos/" + repo + "/pulls?page=1";

        HttpGet httpGet = new HttpGet(url);
        CloseableHttpResponse response1 = httpclient.execute(httpGet);
        Gson gson = new Gson();

        Type listType = new TypeToken<List<GitHubPullRequest>>() {}.getType();

        try {
            HttpEntity entity1 = response1.getEntity();
            // do something useful with the response body
            // and ensure it is fully consumed

            String jsonStr = EntityUtils.toString(entity1, "UTF-8");
            List<GitHubPullRequest> prList = gson.fromJson(jsonStr, listType);

            // 把 user.login 放到 author，匹配测试要求
            for (GitHubPullRequest pr : prList) {
                pr.author = pr.user.login;
            }

            return prList;
        } finally {
            response1.close();
        }
    }

    public static void main(String[] args) throws IOException {
       List<GitHubPullRequest> list = getFirstPageOfPullRequests("gradle/gradle");

       System.out.println(list.get(0).getNumber());

//       Crawler CrawlerItem = new Crawler(list.get(0).number);
    }
}
