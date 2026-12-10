package portfolio.fintrack.controller.auth;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import portfolio.fintrack.dto.auth.AuthResponse;
import portfolio.fintrack.dto.auth.LoginRequest;
import portfolio.fintrack.dto.auth.RegisterRequest;
import portfolio.fintrack.service.auth.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request){
        return service.register(request);
    }

    //rota em cima
    @PostMapping("/login")
    //recebe o DTO
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        //chama a service e devolve
        return service.login(request);
    }
}
