package com.atguigu.exam.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * projectName: com.atguigu.exam.config
 *
 * @author: Zhao Weifeng
 * description:
 */
@Configuration
public class Knife4jConfiguration {


    /**
     * Configure the OpenAPI documentation information.
     * Sets the title, description, version, and other basic information of the API documentation.
     * Knife4j automatically reads this information and generates a nicely formatted documentation page.
     *
     * @return the OpenAPI configuration object
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🎓 Smart Exam System API Documentation") // API documentation title, with an emoji icon
                        .description("📚 Backend interface documentation for the Smart Exam System, providing a complete RESTful API service\n\n" +
                                "✨ Main feature modules:\n" +
                                "• 🧠 Question management: supports CRUD for multiple choice, true/false, and short answer questions\n" +
                                "• 📝 Paper management: manual paper composition and AI smart paper composition\n" +
                                "• 🎨 Banner management: image upload and management of home page banners\n" +
                                "• 📊 Exam records: exam result statistics and analysis\n" +
                                "• 🔔 Notice management: publishing and management of system announcements") // API documentation description, in markdown format
                        .version("v1.0.0"));
    }


    //1. User management, two sets of structure [Implemented]
    @Bean
    public GroupedOpenApi userAPI() {

        return GroupedOpenApi.builder().group("User Information Management").
                pathsToMatch(
                        "/api/user/**"
                ).
                build();
    }

    //2. Question information management, 5+16 = 21 sets of endpoints [Implemented]
    @Bean
    public GroupedOpenApi questionsAPI() {

        return GroupedOpenApi.builder().group("Question Information Management").
                pathsToMatch(
                        "/api/categories/**",
                        "/api/questions/**"
                ).
                build();
    }



    //3. Paper information management, 7+5+4=16 sets of endpoints [Implemented]
    @Bean
    public GroupedOpenApi papersAPI() {

        return GroupedOpenApi.builder().group("Exam Information Management").
                pathsToMatch(
                        "/api/papers/**",
                        "/api/exams/**",
                        "/api/exam-records/**"
                ).
                build();
    }

    //4. Video information management (admin-side video, client-side video, video categories), 8+7+7=22 sets of endpoints [Not implemented]
    @Bean
    public GroupedOpenApi videosAPI() {

        return GroupedOpenApi.builder().group("Video Information Management").
                pathsToMatch(
                        "/api/admin/videos/**",
                        "/api/videos/**",
                        "/api/video-categories/**"
                ).
                build();
    }


    //5. System information management (video and banners), 16 sets of endpoints [Banners implemented, file upload explained]
    @Bean
    public GroupedOpenApi systemAPI() {

        return GroupedOpenApi.builder().group("System Information Management").
                pathsToMatch(
                        "/api/banners/**",
                        "/api/notices/**"
                ).
                build();
    }


    //6. Other information management (statistics, file queries, debug), 4 sets of endpoints [File queries implemented]
    @Bean
    public GroupedOpenApi otherAPI() {

        return GroupedOpenApi.builder().group("Other Content Management").
                pathsToMatch(
                        "/api/stats/**",
                        "/files/**",
                        "/api/debug/**"
                ).
                build();
    }


}
