package com.example.messagingstompwebsocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
public class GreetingController {


	@MessageMapping("/hello")
	@SendTo("/topic/greetings")
	public Greeting greeting(HelloMessage message) throws Exception {
		Thread.sleep(1000); // simulated delay
		//클라이언트가 메시지를 보낸 후 서버가 메시지를 비동기식으로 처리하는 데 필요한 시간만큼
		//오래 걸릴 수 있음을 보여주기 위한 것
		return new Greeting("Hello, " + HtmlUtils.htmlEscape(message.getName()) + "!" );
	}

	@MessageMapping("/chat")
	@SendTo("/topic/greetings")
	public Greeting chatting(HelloMessage message) throws Exception {
		Thread.sleep(1000); // simulated delay
//		String messageLine = "\n" + message.getMessage().toString();
		return new Greeting( HtmlUtils.htmlEscape(message.getName())
				+ " : " + HtmlUtils.htmlEscape(message.getMessage()));
	}


}
