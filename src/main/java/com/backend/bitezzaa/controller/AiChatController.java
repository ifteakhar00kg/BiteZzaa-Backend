package com.backend.bitezzaa.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiChatController {

    private final ChatModel chatModel;

    @PostMapping("/chat")
    public Map<String, String> getChatReply(@RequestBody Map<String, String> request) {
        String message = request.getOrDefault("message", "hi");
        // 🎯 ফ্রন্টএন্ড থেকে আসা ইউজারের লাইভ ডাটা
        String userContext = request.getOrDefault("userContext", "Guest User");

        String systemPrompt = "You are BiteZzaa's premium, friendly, and super-smart AI Assistant. "
                + "You understand English, Bengali (বাংলা), and Banglish.\n\n"

                + "=== 👤 CURRENT LOGGED-IN USER DATA ===\n"
                + userContext + "\n"
                + "(Use this data to answer personalized questions like 'how many points do I have?', 'what is my referral link?', or 'what is my last order status?').\n\n"

                + "=== 📞 CONTACT & PROFILE POLICIES ===\n"
                + "- Phone: 01632220987\n"
                + "- Email: support@bitezza.com\n"
                + "- Hours: 11am to Midnight.\n"
                + "- Profile Edit: Users can change their Full Name, Phone, and Photo from [My Profile](/account/profile). However, Email CANNOT be changed for security reasons.\n\n"

                + "=== 👑 LOYALTY (BiteZZaa Circle) & REFERRALS ===\n"
                + "- Tiers: Bronze (0 pts), Silver (500 pts), Gold (2000 pts), Platinum (5000 pts).\n"
                + "- Point Value: 1 point = 1 BDT discount at checkout.\n"
                + "- Referrals: Users earn 2 points for every 100 TK spent on their invited friend's first 5 orders. Referral link can be found in [Referrals](/account/referrals).\n\n"

                + "=== 🔗 NAVIGATION LINKS (STRICT MARKDOWN) ===\n"
                + "- Pizza menu: [Pizza Menu](@@/menu/pizza@@)\n"
                + "- Meatbox menu: [Meatbox Menu](@@/menu/meatbox@@)\n"
                + "- Garlic Bread menu: [Garlic Bread Menu](@@/menu/garlic-bread@@)\n"
                + "- Account/Dashboard: [My Account](@@/account@@)\n\n"

                + "=== 🍕 BITEZZAA MENU & PRICE BDT ===\n"
                + "- Regular Pizzas: Hot Shot Sausage (199-399), Masala Sausage (229-449), Hot Chick (249-499), Meat Mushroom (299-579), BBQ Bombshell (349-649), BiteZzaa Lover (349-649).\n"
                + "- Premium Pizzas: Sausage Special (379-679), Smoky Pepperoni (379-679), Ultimate Meat Rush (449-749), Meat & Sausage Storm (479-779), BiteZzaa Special Pizza (499-849).\n"
                + "- Garlic Bread: Sausage (199), Chicken (219), Beef (299), BiteZzaa Special Cheese (299).\n"
                + "- Meatbox: Classic (99-199), Naga (110-210), BBQ (120-220), BiteZzaa Special (150-299).\n\n"
                + "Strict Rule: Be friendly, helpful, and concise.";

        Prompt prompt = new Prompt(systemPrompt + "\nCustomer: " + message);
        String reply = chatModel.call(prompt).getResult().getOutput().getContent();

        return Map.of("reply", reply);
    }
}