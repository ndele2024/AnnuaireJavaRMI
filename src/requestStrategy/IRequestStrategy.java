package requestStrategy;

import entity.AbstractResponse;
import repository.GestionnaireMembre;

public interface IRequestStrategy {
    AbstractResponse executeRequestStrategy(GestionnaireMembre gestionnaireMembre);
}
