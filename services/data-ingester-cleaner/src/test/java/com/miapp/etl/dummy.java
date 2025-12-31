package com.miapp.etl;

import com.miapp.etl.utils.SourceConfig;

public class dummy {

    public static void main(String[] args) {
        SourceConfig config = new SourceConfig("s", ".*elespectador.com/(actualidad|economia|politica)/[^/]+-.*", "s");
        System.out.println(config.isValid("https://www.elespectador.com/colombia-20/..."));
    }
}
