package poly.edu.duy.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import poly.edu.duy.entity.Account;

@Controller
@RequestMapping("/auth")
public class AuthController {
	@GetMapping("/login")
	public String loginForm() {
		return "auth/login";
	}

	@PostMapping("/login")
	public String loginCheck(@RequestParam String username, @RequestParam String password,
			@RequestParam Optional<Boolean> remember) {
		return "auth/login";
	}

	@GetMapping("/logout")
	public String logout() {
		return "redirect:/auth/login";
	}

	@GetMapping("/sign-up")
	public String signUpForm() {
		return "auth/sign-up";
	}

	@PostMapping("/sign-up")
	public String signUpSave(Account account) {
		return "auth/sign-up";
	}

	@GetMapping("/active/{username}")
	public String activate(@PathVariable String username) {
		return "redirect:/auth/login";
	}

	@GetMapping("/forgot-password")
	public String forgotPasswordForm() {
		return "auth/forgot-password";
	}

	@PostMapping("/forgot-password")
	public String forgotPasswordFind(@RequestParam String email) {
		return "redirect:/auth/login";
	}

	@GetMapping("/change-password")
	public String changePasswordForm() {
		return "account/profile";
	}

	@PostMapping("/change-password")
	public String changePasswordFind(@RequestParam String username, @RequestParam String password,
			@RequestParam String newpass, @RequestParam String confirm) {
		return "redirect:/auth/login";
	}
}
