package com.miapp.etl.load;

import com.miapp.etl.NewScheme;
import org.apache.spark.sql.Dataset;

public interface NewsRepository {
    void save(Dataset<NewScheme> data, String path);
}
