package KiemThu.Nhom3_Zoo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path uploadsRoot = uploadDir.getParent() != null ? uploadDir.getParent() : uploadDir;

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadsRoot.toString() + "/");

        registry.addResourceHandler("/feedbacks/**")
                .addResourceLocations("file:" + uploadDir.toString() + "/");
    }
}
