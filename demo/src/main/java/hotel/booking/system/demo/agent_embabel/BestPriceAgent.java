package hotel.booking.system.demo.agent_embabel;

import com.embabel.agent.api.annotation.AchievesGoal;
import com.embabel.agent.api.annotation.Action;
import com.embabel.agent.api.annotation.Agent;
import com.embabel.agent.api.common.OperationContext;
import com.embabel.agent.domain.io.UserInput;
import hotel.booking.system.demo.dto.*;

@Agent(description = "Find best price for hotel booking")
public class BestPriceAgent {

    private final BestPriceFinder bestPriceFinder;

    public BestPriceAgent(BestPriceFinder bestPriceFinder) {
        this.bestPriceFinder = bestPriceFinder;
    }

    @Action
    public BestPriceCriteria extractCriteria(UserInput userInput, OperationContext context) {
        // Typed extraction from natural language using an LLM:
        // “Athens from 2026-06-10 to 2026-06-14 for 2 guests”
        return context.ai()
                .withDefaultLlm()
                .createObject("""
                    Extract hotel search criteria from user input.
                    Return JSON matching BestPriceCriteria with:
                    - location (string)
                    - startDate (YYYY-MM-DD)
                    - endDate (YYYY-MM-DD)
                    - guests (int)
                    
                    User input:
                    %s
                    """.formatted(userInput.getContent()), BestPriceCriteria.class);
    }

    @Action
    public BestHotelDeal findBestDeal(BestPriceCriteria criteria) {
        // pure domain code (no LLM)
        return bestPriceFinder.findCheapestAvailable(criteria);
    }

    @AchievesGoal(description = "Return a user-friendly explanation of the best deal")
    @Action
    public BestPriceWriteUp writeup(BestPriceCriteria criteria, BestHotelDeal deal, OperationContext context) {
        String prompt = """
            Write a short markdown answer proposing the best hotel deal.
            Include:
            - property name
            - location
            - dates
            - total price
            - brief reasoning (why it was selected)
            
            Criteria: %s
            Deal: %s
            """.formatted(criteria, deal);

        return context.ai().withDefaultLlm().createObject(prompt, BestPriceWriteUp.class);
    }
}
