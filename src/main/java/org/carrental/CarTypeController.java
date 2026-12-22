package org.carrental;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class CarTypeController {
    @GetMapping("/car-types")
    public CarType[] carTypes() {
        return CarType.values();
    }


}
