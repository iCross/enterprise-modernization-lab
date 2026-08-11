CREATE TABLE products (
  code VARCHAR(32) PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  active BOOLEAN NOT NULL
);

CREATE TABLE quotes (
  id VARCHAR(36) PRIMARY KEY,
  product_code VARCHAR(32) NOT NULL REFERENCES products(code),
  applicant_age INTEGER NOT NULL,
  coverage_amount NUMERIC(19, 2) NOT NULL,
  annual_premium NUMERIC(19, 2) NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE policies (
  id VARCHAR(36) PRIMARY KEY,
  quote_id VARCHAR(36) NOT NULL UNIQUE REFERENCES quotes(id),
  policy_number VARCHAR(32) NOT NULL UNIQUE,
  effective_date DATE NOT NULL,
  status VARCHAR(24) NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
