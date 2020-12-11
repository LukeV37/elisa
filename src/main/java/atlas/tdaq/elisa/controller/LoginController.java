package atlas.tdaq.elisa.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {
	protected final Logger logger = LogManager.getLogger(getClass());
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
}
