package ifpr.edu.br.mooc.usuarios.controller;

import ifpr.edu.br.mooc.usuarios.dto.CorrectNameRequest;
import ifpr.edu.br.mooc.usuarios.dto.DeleteAccountRequest;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface AccountController {

    ResponseEntity<Map<String, Object>> export();

    ResponseEntity<Void> delete(DeleteAccountRequest request, HttpServletRequest httpRequest);

    ResponseEntity<UserResponse> correctName(Long userId, CorrectNameRequest request);
}
