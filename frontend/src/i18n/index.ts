import { fa } from "./fa";

type Vars = Record<string, string | number>;

export function t(key: string, vars?: Vars): string {
  const template = fa[key] ?? key;
  if (!vars) {
    return template;
  }
  return template.replace(/\{(\w+)\}/g, (_, name: string) =>
    name in vars ? String(vars[name]) : `{${name}}`,
  );
}

export function hasKey(key: string): boolean {
  return key in fa;
}