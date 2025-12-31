# E-commerce GraphQL API with Spring Boot

A complete e-commerce GraphQL API implementation using Spring Boot, demonstrating modern API design with GraphQL, JPA, and relational data modeling.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Database Schema](#database-schema)
- [API Documentation](#api-documentation)
- [Usage Examples](#usage-examples)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Production Considerations](#production-considerations)
- [Contributing](#contributing)
- [License](#license)

## Features

- **GraphQL API** with Spring Boot GraphQL
- **Complete CRUD operations** for Users, Products, Orders
- **Nested queries** - fetch related data in a single request
- **JPA/Hibernate** for database operations
- **Automatic relationship handling** between entities
- **Input validation** and error handling
- **H2 in-memory database** for quick setup
- **GraphQL interface** for testing queries

## Technology Stack

- **Java 21+**
- **Spring Boot 4.x**
- **Spring Data JPA**
- **Spring GraphQL**
- **H2 Database** (can be replaced with PostgreSQL/MySQL)
- **Maven**

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/AzizImani/graphqldemo.git
   cd graphqldemo
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access GraphQL interface**
   ```
   http://localhost:8080/graphql
   ```

5. **Access H2 Console** (optional)
   ```
   http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:ecommerce
   ```

### Entities

- **User**: Customer information and authentication
- **Product**: Product catalog with pricing and inventory
- **Order**: Purchase transactions with status tracking
- **OrderItem**: Junction table linking orders and products with quantities

## API Documentation

### Queries

#### Get All Users
```graphql
query {
  users {
    userId
    username
    email
    firstName
    lastName
    orders {
      orderId
      totalAmount
    }
  }
}
```

#### Get User by ID
```graphql
query {
  user(id: 1) {
    userId
    username
    email
    orders {
      orderId
      status
      totalAmount
    }
  }
}
```

#### Get All Products
```graphql
query {
  products {
    productId
    name
    description
    price
    stockQuantity
    category
  }
}
```

#### Get Product by ID
```graphql
query {
  product(id: 1) {
    productId
    name
    price
    stockQuantity
  }
}
```

#### Get Products by Category
```graphql
query {
  productsByCategory(category: "Electronics") {
    productId
    name
    price
  }
}
```

#### Get All Orders
```graphql
query {
  orders {
    id
    orderDate
    status
    totalAmount
    user {
      username
      email
    }
    orderItems {
      quantity
      unitPrice
      product {
        name
      }
    }
  }
}
```

#### Get Order by ID
```graphql
query {
  order(id: 1) {
    id
    status
    totalAmount
    shippingAddress
    orderItems {
      quantity
      product {
        name
        price
      }
    }
  }
}
```

#### Get Orders by User
```graphql
query {
  ordersByUser(userId: 1) {
    id
    orderDate
    totalAmount
    status
  }
}
```

### Mutations

#### Create User
```graphql
mutation {
  createUser(input: {
    username: "john_doe"
    email: "john@example.com"
    password: "password123"
    firstName: "John"
    lastName: "Doe"
    phone: "+1234567890"
  }) {
    id
    username
    email
  }
}
```

#### Create Product
```graphql
mutation {
  createProduct(input: {
    name: "Laptop Pro"
    description: "High-performance laptop"
    price: 1299.99
    stockQuantity: 50
    category: "Electronics"
    imageUrl: "https://example.com/laptop.jpg"
  }) {
    productId
    name
    price
  }
}
```

#### Create Order
```graphql
mutation {
  createOrder(input: {
    userId: 1
    shippingAddress: "123 Main St, New York, NY 10001"
    paymentMethod: "Credit Card"
    items: [
      { productId: 1, quantity: 2 }
      { productId: 2, quantity: 1 }
    ]
  }) {
    id
    totalAmount
    status
    orderItems {
      quantity
      unitPrice
      product {
        name
      }
    }
  }
}
```

## Usage Examples

### Fetching Orders with Customer Details in One Call

One of GraphQL's key advantages is fetching nested related data in a single request:

```graphql
query {
  orders {
    id
    orderDate
    status
    totalAmount
    user {
      id
      username
      email
      firstName
      lastName
    }
    orderItems {
      quantity
      unitPrice
      subtotal
      product {
        productId
        name
        price
        category
      }
    }
  }
}
```

This single query fetches:
- Order details
- Associated customer information
- All order items
- Product details for each item

No need for multiple REST API calls!

## Project Structure

```
src/
├── main/
│   ├── java/com/aimani/graphqldemo/
│   │   ├── entities/
│   │   │   ├── User.java
│   │   │   ├── Order.java
│   │   │   ├── Product.java
│   │   │   └── OrderItem.java
│   │   ├── repositories/
│   │   │   ├── UserRepository.java
│   │   │   ├── OrderRepository.java
│   │   │   ├── ProductRepository.java
│   │   │   └── OrderItemRepository.java
│   │   ├── services/
│   │   │   ├── UserService.java
│   │   │   ├── OrderService.java
│   │   │   └── ProductService.java
│   │   ├── controllers/
│   │   │   ├── UserController.java
│   │   │   ├── OrderController.java
│   │   │   └── ProductController.java
│   │   └── models/
│   │       ├── CreateUserInput.java
│   │       ├── CreateOrderInput.java
│   │       ├── CreateProductInput.java
│   │       └── OrderItemInput.java
│   └── resources/
│       ├── graphql/
│       │   └── schema.graphqls
│       └── application.yaml
```

## Production Considerations

While this implementation works well for development and learning, consider the following for production:

### 1. N+1 Query Problem

The current implementation may suffer from the N+1 problem. Implement **DataLoaders** to batch database queries:

```java
@Bean
public DataLoader<Long, User> userDataLoader(UserRepository userRepository) {
    return DataLoader.newDataLoader(userIds -> 
        CompletableFuture.supplyAsync(() -> 
            userRepository.findAllById(userIds)
        )
    );
}
```

### 2. Query Complexity Limits

Add query depth and complexity limits to prevent abuse:

```java
@Bean
public GraphQL graphQL(GraphQLSchema schema) {
    return GraphQL.newGraphQL(schema)
        .instrumentation(new MaxQueryDepthInstrumentation(10))
        .build();
}
```

### 3. Security

- Add authentication and authorization
- Implement field-level security
- Validate all input data
- Use HTTPS in production

### 4. Database

Replace H2 with a production database:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### 5. Monitoring and Logging

- Add GraphQL query logging
- Implement performance monitoring
- Track query execution times
- Set up error tracking (e.g., Sentry)

### 6. Alternative Frameworks

Consider these alternatives for advanced features:

- **Netflix DGS Framework**: Better production features, DataLoader support
- **GraphQL Java**: Maximum control over implementation
- **Apollo Federation**: For microservices architecture

## Acknowledgments

- [Spring GraphQL Documentation](https://docs.spring.io/spring-graphql/docs/current/reference/html/)
- [GraphQL Java](https://www.graphql-java.com/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)