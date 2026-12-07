package use_case.find_floor;
import entity.FloorSection;
import java.util.List;

/**
 * Gives the Find Floor use case the sections of the Robarts Stacks,
 * without the use case knowing where that data stored
 */
public interface FindFloorDataAccessInterface {

    /**
     * Returns every section of the stacks., in shelf order
     *
     * @return the floor sections
     */

    List<FloorSection> getFloorSections();
}
