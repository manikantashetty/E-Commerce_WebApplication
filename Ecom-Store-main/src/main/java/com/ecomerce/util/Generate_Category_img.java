//package com.ecomerce.util;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import java.io.BufferedReader;
//import java.io.FileInputStream;
//import java.io.InputStreamReader;
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.Base64;
//import java.util.List;
//import java.util.stream.Collectors;
//
////...imports...
//
//public class Generate_Category_img {
//
// static final String PROJECT_ROOT = "C:\\Users\\Public\\Github-uplodes\\Notes\\Spring\\Spring_AOP and Spring MicriServices\\Shopping_Cart____777777\\";
// static final String SRC_OUTPUT = PROJECT_ROOT + "src\\main\\resources\\static\\img\\category_img\\";
// static final String TARGET_OUTPUT = PROJECT_ROOT + "target\\classes\\static\\img\\category_img\\";
// static final String PRODUCT_LIST = PROJECT_ROOT + "Catagory.txt";
// static final String SD_API = "http://127.0.0.1:7860/sdapi/v1/txt2img";
//
// static final int WIDTH = 512;
// static final int HEIGHT = 512;
// static final int STEPS = 10;
// static final double CFG_SCALE = 5.5;
// static final String SAMPLER = "Euler";
//
// static final String BASE_PROMPT = "high quality photo of %s, isolated on white background, centered";
// static final String NEGATIVE_PROMPT = "bad quality, low resolution, text, watermark";
//
// public static void main(String[] args) throws Exception {
//     System.out.println("🚀 Starting Product Image Generator (FAST MODE)...");
//     ensureDirs();
//     var products = loadProducts();
//
//     if (products.isEmpty()) {
//         System.out.println("❌ No products found in products.txt.");
//         return;
//     }
//     System.out.println("✅ Found " + products.size() + " products to generate.\n");
//
//     HttpClient client = HttpClient.newBuilder().build();
//     ObjectMapper mapper = new ObjectMapper();
//     int success = 0;
//
//     for (int i = 0; i < products.size(); i++) {
//         String product = products.get(i);
//         System.out.println("\n⏳ Generating: " + product);
//
//         String payload = """
//             {
//               "prompt": %s,
//               "negative_prompt": %s,
//               "width": %d,
//               "height": %d,
//               "steps": %d,
//               "cfg_scale": %s,
//               "sampler_name": %s
//             }
//             """.formatted(
//                 json(String.format(BASE_PROMPT, product)),
//                 json(NEGATIVE_PROMPT),
//                 WIDTH, HEIGHT, STEPS,
//                 Double.toString(CFG_SCALE),
//                 json(SAMPLER)
//             );
//
//         HttpRequest request = HttpRequest.newBuilder()
//                 .uri(URI.create(SD_API))
//                 .header("Content-Type", "application/json")
//                 .timeout(Duration.ofMinutes(i == 0 ? 10 : 1))  // 3 min for first call
//                 .POST(HttpRequest.BodyPublishers.ofString(payload))
//                 .build();
//
//         try {
//             var response = client.send(request, HttpResponse.BodyHandlers.ofString());
//             if (response.statusCode() != 200) {
//                 System.out.println("❌ HTTP " + response.statusCode() + " for " + product);
//                 System.out.println("🔍 " + response.body());
//                 continue;
//             }
//
//             byte[] imgBytes = Base64.getDecoder().decode(
//                     mapper.readTree(response.body()).get("images").get(0).asText());
//             saveImage(sanitize(product) + ".png", imgBytes);
//             System.out.println("✅ Saved image.");
//             success++;
//         } catch (Exception e) {
//             System.out.println("⚠️ Error: " + e.getMessage());
//         }
//     }
//
//     System.out.println("\n🎉 Done. Generated " + success + " images total.");
// }
//
// private static void saveImage(String name, byte[] data) throws Exception {
//     Files.write(Path.of(SRC_OUTPUT, name), data);
//     Files.write(Path.of(TARGET_OUTPUT, name), data);
// }
//
// private static List<String> loadProducts() throws Exception {
//     try (var br = new BufferedReader(
//             new InputStreamReader(new FileInputStream(PRODUCT_LIST), StandardCharsets.UTF_8))) {
//         return br.lines().map(String::trim).filter(s -> !s.isBlank()).collect(Collectors.toList());
//     }
// }
//
// private static void ensureDirs() throws Exception {
//     Files.createDirectories(Path.of(SRC_OUTPUT));
//     Files.createDirectories(Path.of(TARGET_OUTPUT));
// }
//
// private static String sanitize(String s) {
//     return s.replaceAll("[^A-Za-z0-9]", "_").replaceAll("_+", "_");
// }
//
// private static String json(String s) {
//     return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
// }
//}
