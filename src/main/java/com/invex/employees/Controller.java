package com.invex.employees;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

record Sample(int id, String name){}

@RestController
@RequestMapping("/employees/api/v1")
public class Controller {

    @GetMapping("/getAll")
    public List<Sample> getSample(){
        return List.of(new Sample(1, "Ready"));
    }
}
