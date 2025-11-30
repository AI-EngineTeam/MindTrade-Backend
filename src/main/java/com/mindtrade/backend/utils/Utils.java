package com.mindtrade.backend.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Pattern;

public class Utils {
    public static boolean isValidEmail(String susEmail){
        return Pattern.compile("^(.+)@(.+)$").matcher(susEmail).matches();
    }
    public static boolean isValidString(Object susText){
        return Objects.nonNull(susText) && !susText.toString().trim().isEmpty();
    }

    public static boolean isValidNumber(Object susNumber){
        if(Objects.nonNull(susNumber) && !susNumber.toString().trim().isEmpty()){
            try{
                Double.parseDouble(susNumber.toString());
                return true;
            } catch (Exception ignored){}
        }
        return false;
    }
    public static String generateOTP(){
        StringBuilder strNum = new StringBuilder();
        for(int i = 0; i < 6; i++) {
            strNum.append(new Random().nextInt(10));
        }
        return strNum.toString();
    }
    public static ResponseEntity<?> success(String message, Object result) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        if(Objects.nonNull(result)){
            response.put("result", result);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public static ResponseEntity<?> unauthorized() {
        return new ResponseEntity<>("You don't have permission permission to perform this action", HttpStatus.UNAUTHORIZED);
    }
    public static ResponseEntity<?> exception() {
        return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static ResponseEntity<?> badRequest() {
        return new ResponseEntity<>("Invalid Parameters", HttpStatus.BAD_REQUEST);
    }



}
