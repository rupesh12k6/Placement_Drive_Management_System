package org.example.placement_drive_management;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "cloudinary.url=",
        "cloudinary.cloud_name=",
        "cloudinary.api_key=",
        "cloudinary.api_secret="
})
class PlacementDriveManagementApplicationTests {

    @Test
    void contextLoads() {
    }

}
