/**
 * API contracts. Re-exported from the types generated from the backend OpenAPI document
 * (`npm run api:types` → src/lib/api/schema.d.ts), so the front end breaks at compile time
 * whenever the API changes.
 */
import type { components } from "@/lib/api/schema";

type Schemas = components["schemas"];

export type Account = Schemas["AccountResponse"];
export type AuthResponse = Schemas["AuthResponse"];
export type FieldValidationResponse = Schemas["FieldValidationResponse"];
export type MessageResponse = Schemas["MessageResponse"];
