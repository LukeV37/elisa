package atlas.tdaq.elisa.repository;

import java.io.IOException;
import java.io.OutputStream;
import java.io.FileNotFoundException;
import org.springframework.dao.DataAccessException;

import atlas.tdaq.elisa.model.Image;

public interface ImageDatabase {

	void streamImage(String name, OutputStream os) throws DataAccessException;

	long storeImage(Image image) throws DataAccessException, IOException;

}
