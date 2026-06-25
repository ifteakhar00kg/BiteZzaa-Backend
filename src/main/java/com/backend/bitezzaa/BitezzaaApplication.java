package com.backend.bitezzaa;

import com.backend.bitezzaa.entity.Category;
import com.backend.bitezzaa.enums.AppRole;
import com.backend.bitezzaa.enums.ProductKind;
import com.backend.bitezzaa.repository.CategoryRepository;
import com.backend.bitezzaa.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BitezzaaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BitezzaaApplication.class, args);
	}

	@Bean
	public CommandLineRunner initStoreData(UserRepository userRepository, CategoryRepository categoryRepository) {
		return args -> {
			// ১. নিজেকে ADMIN বানানো
			userRepository.findByEmail("rony00@gmail.com").ifPresent(user -> {
				user.setRole(AppRole.ADMIN);
				userRepository.save(user);
			});

			// ২. ক্যাটাগরি টেবিল খালি থাকলে অটোমেটিক ক্যাটাগরি ইনসার্ট করা
			if (categoryRepository.count() == 0) {
				categoryRepository.save(Category.builder().name("Gourmet Pizzas").slug("gourmet-pizzas").kind(ProductKind.PIZZA).sortOrder(1).build());
				categoryRepository.save(Category.builder().name("Loaded Meatboxes").slug("loaded-meatboxes").kind(ProductKind.MEAT_BOX).sortOrder(2).build());
				categoryRepository.save(Category.builder().name("Sides & Breads").slug("sides-breads").kind(ProductKind.GARLIC_BREAD).sortOrder(3).build());
				System.out.println(">>> [BiteZzaa] Essential food categories initialized in database! <<<");
			}
		};
	}
}