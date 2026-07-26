package net.codejava.service.admin.faq;

import net.codejava.dto.FAQDto;
import net.codejava.entity.FAQ;
import net.codejava.entity.Product;
import net.codejava.repository.FAQRepository;
import net.codejava.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FAQServiceImpl implements FAQService {

    private final FAQRepository faqRepository;
    private final ProductRepository productRepository;

    @Override
    public FAQDto postFAQ(Long productId, FAQDto faqDto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        FAQ faq = new FAQ();
        faq.setQuestion(faqDto.getQuestion());
        faq.setAnswer(faqDto.getAnswer());
        faq.setProduct(product);

        FAQ savedFaq = faqRepository.save(faq);
        return savedFaq.getFAQDto();
    }
}