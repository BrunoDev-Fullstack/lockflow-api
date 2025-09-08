import swaggerJSDoc from "swagger-jsdoc";
import swaggerUi from "swagger-ui-express";

const swaggerOptions = {
definition: {
    openapi: "3.0.0",
    info: {
    title: "LockFlow API",
    version: "1.0.0",
    description: "API de autenticação 2FA invisível para e-commerce/WordPress",
    },
    servers: [
    {
        url: "http://localhost:8088",
    },
    ],
},
  apis: ["./server.js"], // caminho para as rotas com anotações
};

const swaggerSpec = swaggerJSDoc(swaggerOptions);

export function setupSwagger(app) {
app.use("/api-docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
}
