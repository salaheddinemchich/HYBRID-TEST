package com.example;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Same REST paths as the kb-test sibling (no /api prefix) for a direct side-by-side diff. */
@ApplicationPath("/")
public class JaxRsApplication extends Application {
}
