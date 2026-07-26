package net.codejava.service.admin.faq;

import net.codejava.dto.FAQDto;

public interface FAQService {
    FAQDto postFAQ(Long productId, FAQDto faqDto);
}