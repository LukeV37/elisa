package atlas.tdaq.elisa.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class LoginController {

    // inject via application.properties
	/*@Value("${welcome.message:test}")
	private String message = "Hello World";

	@GetMapping("/welcome")
	public String welcome(Map<String, Object> model) {
		model.put("message", this.message);
		return "welcome";
	}
	*/

    @GetMapping("/login")
    public String login(Model model, String error) {
        if(error != null) {
            model.addAttribute("error","Username or pwd is invalid");
        }
        return "login";
    }

    @GetMapping("/index")
	public String index(Map<String, Object> model) {
		return "index";
	}

}
