package repository.inmemory;

import entity.LibraryEntity;
import entity.LibraryRackEntity;
import exception.EntityNotFoundException;

import java.util.*;

public class LibraryRackRepository extends AbstractInMemoryRepository<LibraryRackEntity> {
    private final Map<LibraryEntity, Set<LibraryRackEntity>> rackByLib;

    public LibraryRackRepository() {
        super();
        rackByLib = new HashMap<>();
    }

    @Override
    public LibraryRackEntity save(LibraryRackEntity rackEntity) {
        rackEntity = super.save(rackEntity);
        rackByLib.putIfAbsent(rackEntity.getLibrary(), new HashSet<>());
        rackByLib.get(rackEntity.getLibrary()).add(rackEntity);
        return rackEntity;
    }

    @Override
    public LibraryRackEntity update(LibraryRackEntity l) {
        LibraryRackEntity oldLibRack = getById(l.getId()).orElseThrow();
        l = super.update(l);
        if (!Objects.equals(l.getLibrary(), oldLibRack.getLibrary())) {
            if (!rackByLib.containsKey(oldLibRack.getLibrary()) || !rackByLib.containsKey(l.getLibrary())) {
                throw new EntityNotFoundException(LibraryEntity.class, null);
            }
            if (!rackByLib.get(oldLibRack.getLibrary()).remove(oldLibRack)) {
                throw new EntityNotFoundException(LibraryRackEntity.class, null);
            }
            rackByLib.get(l.getLibrary()).add(l);
        }
        return l;
    }

    @Override
    public LibraryRackEntity delete(LibraryRackEntity l) {
        if (!rackByLib.containsKey(l.getLibrary())) {
            throw new EntityNotFoundException(LibraryEntity.class, null);
        }
        l  = super.delete(l);
        rackByLib.get(l.getLibrary()).remove(l);
        return l;
    }

    public List<LibraryRackEntity> getAllByLibrary(LibraryEntity l) {
        return rackByLib.getOrDefault(l, new HashSet<>()).stream().filter(LibraryRackEntity::isActive).toList();
    }
}
