package com.project.hsh.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice // controller에서 발생하는 모든 예외 감지. 컨트롤러에서 예외 발생시 -> GlobalException이 가로채서 예외처리.
// 컨트롤러마다 try-catch 안써도됨.
public class GlobalExceptionHandler {
    // 잘못된 요청.(게시글 없음 , 댓글 없음 등) 이런 오류 발생시, 컨트롤러 -> 전역 예외처리로 이동.
    @ExceptionHandler(IllegalArgumentException.class) // IllegalArgumentException 예외 발생시 가로챔.
    public ResponseEntity<Map<String , Object>> handleIllegalArgument(IllegalArgumentException e) {
        Map<String , Object> error = new HashMap<>();

/*  Json 형태.
   {
    "status" : 400 ,
    "message" : "해당 게시글이 없습니다. 1111"
    }
*/
        error.put("status" , HttpStatus.BAD_REQUEST.value()); // 400
        error.put("message" , e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // 서버 내부 에러. 모든 예외처리 담당.
    @ExceptionHandler(Exception.class)
    public ResponseEntity <Map<String , Object>> handleException(Exception e) {
        Map<String , Object> error = new HashMap<>();
        error.put("status" , HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("message" , "서버 내부 오류 발생.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
