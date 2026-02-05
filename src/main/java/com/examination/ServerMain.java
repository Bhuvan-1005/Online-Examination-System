package com.examination;

import com.examination.api.ApiServer;
import com.examination.config.DatabaseConfig;

/**
 * Server Main class for Online Examination System API
 * Run this to start the REST API server for frontend integration
 */
public class ServerMain {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  ONLINE EXAMINATION SYSTEM             ║");
        System.out.println("║  REST API Server                       ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // Test database connection
        if (!DatabaseConfig.getInstance().testConnection()) {
            System.err.println("❌ Failed to connect to database.");
            System.err.println("Please check config.properties and ensure MySQL is running.");
            return;
        }

        System.out.println("✅ Database connection successful!");
        System.out.println("Database: online_examination_db\n");

        try {
            // Start API server
            ApiServer.start();
            
            System.out.println("\n📡 Server Status:");
            System.out.println("  - API URL: http://localhost:8080/api");
            System.out.println("  - CORS: Enabled (allowing all origins)");
            System.out.println("  - Available endpoints:");
            System.out.println("    POST /api/auth/login");
            System.out.println("    POST /api/auth/register");
            System.out.println("    GET  /api/users");
            System.out.println("\n💡 Start your frontend with: cd frontend && npm start");
            System.out.println("⚠️  Press Ctrl+C to stop the server\n");
            
            // Keep the server running
            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("❌ Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
