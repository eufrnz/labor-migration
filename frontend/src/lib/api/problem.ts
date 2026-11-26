/** RFC 7807 error returned by the API. `errors` maps request fields to messages. */
export type Problem = {
  status: number;
  title?: string;
  detail?: string;
  errors?: Record<string, string>;
};

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  constructor(problem: Problem) {
    super(problem.detail ?? problem.title ?? "Ocorreu um erro inesperado. Tente novamente mais tarde.");
    this.status = problem.status;
    this.fieldErrors = problem.errors ?? {};
  }
}

export async function toApiError(response: Response): Promise<ApiError> {
  try {
    const body = (await response.json()) as Partial<Problem>;
    return new ApiError({ ...body, status: response.status });
  } catch {
    return new ApiError({ status: response.status });
  }
}

/** Result shape returned by Server Actions (errors cannot cross the server/client boundary as exceptions). */
export type ActionResult<T = undefined> =
  | { ok: true; data: T }
  | { ok: false; message: string; fieldErrors: Record<string, string> };

export function failure(error: unknown): ActionResult<never> {
  if (error instanceof ApiError) {
    return { ok: false, message: error.message, fieldErrors: error.fieldErrors };
  }
  return { ok: false, message: "Não foi possível conectar ao servidor. Tente novamente.", fieldErrors: {} };
}
