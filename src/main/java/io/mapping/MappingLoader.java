package io.mapping;

import model.GoToGeneMapping;

import java.nio.file.Path;

public interface MappingLoader {
    public GoToGeneMapping load(Path path);
}
