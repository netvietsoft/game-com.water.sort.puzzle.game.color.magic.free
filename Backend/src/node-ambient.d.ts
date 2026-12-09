/**
 * Self-contained Node.js Ambient Declarations for Offline TypeScript Compilation
 */
declare var __dirname: string;
declare var __filename: string;
declare var require: {
  (id: string): any;
  main?: any;
};
declare var module: any;
declare var process: {
  env: Record<string, string | undefined>;
  argv: string[];
  execPath: string;
  pid: number;
  exit(code?: number): never;
};
declare class Buffer {
  static concat(list: Buffer[]): Buffer;
  static byteLength(str: string): number;
  toString(encoding?: string): string;
}

declare module "fs" {
  export function existsSync(p: string): boolean;
  export function mkdirSync(p: string, opts?: { recursive?: boolean }): void;
  export function readFileSync(p: string, enc: string): string;
  export function writeFileSync(p: string, data: string, enc?: string): void;
  export function renameSync(oldPath: string, newPath: string): void;
  export function mkdtempSync(prefix: string): string;
}

declare module "path" {
  export function join(...paths: string[]): string;
  export function resolve(...paths: string[]): string;
}

declare module "os" {
  export function tmpdir(): string;
}

declare module "net" {
  export interface Server {
    once(event: string, listener: (...args: any[]) => void): this;
    listen(port: number, host?: string): this;
    close(cb?: () => void): this;
  }
  export function createServer(): Server;
}

declare module "http" {
  export interface IncomingMessage {
    method?: string;
    url?: string;
    on(event: string, listener: (...args: any[]) => void): this;
  }
  export interface ServerResponse {
    statusCode?: number;
    writeHead(statusCode: number, headers?: Record<string, string>): this;
    end(data?: string): void;
  }
  export interface Server {
    listen(port: number, hostname?: string, cb?: () => void): this;
    close(cb?: () => void): this;
  }
  export function createServer(
    handler: (req: IncomingMessage, res: ServerResponse) => void
  ): Server;
  export function request(
    options: Record<string, any>,
    cb: (res: IncomingMessage & { statusCode?: number }) => void
  ): {
    on(event: string, listener: (...args: any[]) => void): void;
    write(chunk: string): void;
    end(): void;
  };
}

declare module "assert" {
  export function strictEqual(actual: any, expected: any, message?: string): void;
  export function deepStrictEqual(actual: any, expected: any, message?: string): void;
  export function ok(value: any, message?: string): void;
}
