package model.request;

import util.StringUtil;

import java.util.Map;
import java.util.Objects;

public record CreateLibraryRequest(String name, String addr, Map<Integer, Integer> racks) {

    public boolean isValid() {
        return StringUtil.isStringValid(name) &&
                StringUtil.isStringValid(addr) &&
                Objects.nonNull(racks) &&
                !racks.isEmpty() &&
                racks.values().stream().allMatch(rackCapacity -> Objects.nonNull(rackCapacity) && rackCapacity > 0);
    }
}
