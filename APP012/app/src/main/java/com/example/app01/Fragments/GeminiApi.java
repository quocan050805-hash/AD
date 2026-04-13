package com.example.app01.Fragments;
import android.os.AsyncTask;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class GeminiApi {
    private static final String GEMINI_API_KEY = "AIzaSyD4qeqWwFSXiMqKst2v-QS_offBfxD_9ZU";
    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

    public interface OnQuestionsReady {
        void onReady(List<Question> questions);
    }

    public static void generateQuestions(String subject, int count, OnQuestionsReady callback) {
        new AsyncTask<Void, Void, List<Question>>() {
            @Override
            protected List<Question> doInBackground(Void... voids) {
                try {
                    URL url = new URL(GEMINI_API_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(30000);

                    JSONObject promptObj = new JSONObject();
                    JSONArray contents = new JSONArray();
                    JSONObject text = new JSONObject();
                    text.put("text", "Hãy tạo " + count + " câu hỏi trắc nghiệm JSON bằng tiếng Việt (và bằng tiếng Anh khi cần thiết) về chủ đề \"" + subject + "\". " +
                            "Mỗi câu có định dạng như sau:\n" +
                            "[\n" +
                            "  {\n" +
                            "    \"question\": \"...\",\n" +
                            "    \"options\": [\"A\", \"B\", \"C\", \"D\"],\n" +
                            "    \"answer\": 1\n" +
                            "  }\n" +
                            "]\n" +
                            "Trong đó 'answer' là chỉ số (0-based) của phương án đúng. Mỗi lần tạo thì câu hỏi phải khác nhau. Chỉ trả về JSON hợp lệ, KHÔNG kèm giải thích.");

                    Log.d("GeminiPrompt", text.getString("text"));

                    JSONObject part = new JSONObject();
                    part.put("parts", new JSONArray().put(text));
                    contents.put(part);
                    promptObj.put("contents", contents);

                    OutputStream os = conn.getOutputStream();
                    os.write(promptObj.toString().getBytes());
                    os.flush();

                    int responseCode = conn.getResponseCode();
                    if (responseCode != HttpURLConnection.HTTP_OK) {
                        Log.e("GeminiError", "HTTP Error: " + responseCode);
                        return null;
                    }

                    String response = new java.util.Scanner(conn.getInputStream()).useDelimiter("\\A").next();

                    JSONObject resObj = new JSONObject(response);
                    String json = resObj.getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts")
                            .getJSONObject(0).getString("text").trim();

                    json = json.replaceAll("```json", "")
                            .replaceAll("```", "")
                            .trim();

                    Log.d("GeminiAnswer", json);

                    JSONArray questionsArray = new JSONArray(json);
                    List<Question> questions = new ArrayList<>();
                    for (int i = 0; i < questionsArray.length(); i++) {
                        JSONObject q = questionsArray.getJSONObject(i);
                        Question question = new Question();
                        question.question = q.getString("question");
                        JSONArray opts = q.getJSONArray("options");
                        question.options = new ArrayList<>();
                        for (int j = 0; j < opts.length(); j++) {
                            question.options.add(opts.getString(j));
                        }
                        question.answerIndex = q.getInt("answer");
                        questions.add(question);
                    }
                    return questions;

                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e("GeminiError", "Exception: " + e.getMessage());
                    return null;
                }
            }

            @Override
            protected void onPostExecute(List<Question> result) {
                // ✅ FIX CHÍNH: Luôn gọi callback dù thành công hay thất bại
                // Bug cũ: khi result == null chỉ log mà không gọi callback
                // → LoadingActivity không nhận được gì → treo vô thời hạn
                callback.onReady(result);
            }
        }.execute();
    }

    public interface OnFeedbackReady {
        void onReady(String feedback);
    }

    public static void generateFeedback(List<Question> questions, OnFeedbackReady callback) {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    URL url = new URL(GEMINI_API_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(30000);

                    StringBuilder promptBuilder = new StringBuilder();
                    promptBuilder.append("Hãy phân tích kết quả bài kiểm tra sau và tạo một báo cáo chuyên nghiệp:\n\n");

                    if (questions != null && !questions.isEmpty()) {
                        int correctCount = 0;
                        for (int i = 0; i < questions.size(); i++) {
                            Question q = questions.get(i);
                            boolean isCorrect = (q.userAnswer == q.answerIndex);
                            if (isCorrect) correctCount++;

                            promptBuilder.append("Câu hỏi ").append(i+1).append(": ").append(q.question).append("\n");
                            promptBuilder.append("Các lựa chọn:\n");
                            for (int j = 0; j < q.options.size(); j++) {
                                promptBuilder.append("   ").append((char)('A' + j)).append(". ").append(q.options.get(j)).append("\n");
                            }
                            promptBuilder.append("Đáp án đúng: ").append((char)('A' + q.answerIndex))
                                    .append(" (").append(q.options.get(q.answerIndex)).append(")\n");
                            promptBuilder.append("Người dùng chọn: ");

                            if (q.userAnswer >= 0 && q.userAnswer < q.options.size()) {
                                promptBuilder.append((char)('A' + q.userAnswer))
                                        .append(" (").append(q.options.get(q.userAnswer)).append(")");
                                promptBuilder.append(isCorrect ? " ✓" : " ✗");
                            } else {
                                promptBuilder.append("Không chọn");
                            }
                            promptBuilder.append("\n\n");
                        }

                        promptBuilder.append("Tổng điểm: ").append(correctCount).append("/").append(questions.size()).append("\n\n");
                        promptBuilder.append("HƯỚNG DẪN ĐỊNH DẠNG BÁO CÁO:\n");
                        promptBuilder.append("- Bắt đầu với một câu đánh giá SIÊU NGẮN GỌN\n");
                        promptBuilder.append("- Sử dụng tiếng Việt chuẩn và chuyên nghiệp\n");
                        promptBuilder.append("- KHÔNG ĐỊNH DẠNG CHỮ toàn bộ phản hồi, chỉ cần viết PLAIN TEXT\n");
                        promptBuilder.append("- Các ý phải sử dụng gạch đầu dòng (-)\n");
                        promptBuilder.append("- Viết các tiêu đề chính ngắn gọn và rõ ràng\n");
                        promptBuilder.append("- Giữ các đoạn văn ngắn (tối đa 3 dòng)\n\n");
                        promptBuilder.append("NỘI DUNG CẦN CÓ TRONG BÁO CÁO:\n");
                        promptBuilder.append("1. Điểm mạnh: Liệt kê các điểm mạnh chính (3-4 ý ngắn gọn)\n");
                        promptBuilder.append("2. Điểm yếu: Liệt kê các điểm yếu chính (3-4 ý ngắn gọn)\n");
                        promptBuilder.append("3. Kiến thức cần ôn tập: Liệt kê cụ thể các khái niệm/kiến thức cần củng cố\n");
                        promptBuilder.append("4. Đề xuất học tập: Đưa ra 2-3 gợi ý cụ thể để cải thiện\n\n");
                        promptBuilder.append("Viết báo cáo chuyên nghiệp, súc tích nhưng thân thiện và khích lệ.");
                    }

                    Log.d("GeminiPrompt", promptBuilder.toString());

                    JSONObject payload = new JSONObject();
                    JSONArray contents = new JSONArray();
                    JSONObject content = new JSONObject();
                    content.put("parts", new JSONArray().put(new JSONObject().put("text", promptBuilder.toString())));
                    contents.put(content);
                    payload.put("contents", contents);

                    OutputStream os = conn.getOutputStream();
                    os.write(payload.toString().getBytes());
                    os.flush();

                    int responseCode = conn.getResponseCode();
                    if (responseCode != HttpURLConnection.HTTP_OK) {
                        return "Lỗi kết nối đến AI (" + responseCode + ")";
                    }

                    String response = new java.util.Scanner(conn.getInputStream()).useDelimiter("\\A").next();
                    JSONObject resObj = new JSONObject(response);
                    String reply = resObj.getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts")
                            .getJSONObject(0).getString("text").trim();

                    Log.d("GeminiFeedback", reply);
                    return reply;

                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e("GeminiError", "Lỗi khi gửi yêu cầu API: " + e.getMessage());
                    return "Không thể tạo phản hồi. Vui lòng thử lại sau.";
                }
            }

            @Override
            protected void onPostExecute(String result) {
                callback.onReady(result);
            }
        }.execute();
    }
}