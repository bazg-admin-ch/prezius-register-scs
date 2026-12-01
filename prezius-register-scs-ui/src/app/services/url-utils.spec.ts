import { removeTrailingSlashes } from './url-utils';

describe('removeTrailingSlashes', () => {
  it.each([
    { name: 'an empty string', input: '', expected: '' },
    { name: 'one slash', input: '/', expected: '' },
    { name: 'only slashes', input: '////', expected: '' },
    { name: 'a host without a trailing slash', input: 'https://example.test', expected: 'https://example.test' },
    { name: 'one trailing slash', input: 'https://example.test/', expected: 'https://example.test' },
    { name: 'multiple trailing slashes', input: 'https://example.test////', expected: 'https://example.test' },
    {
      name: 'a local service context path and port',
      input: 'http://localhost:4297/prezius-application///',
      expected: 'http://localhost:4297/prezius-application',
    },
    { name: 'a relative service context path', input: '/prezius-input///', expected: '/prezius-input' },
    { name: 'internal repeated slashes', input: 'https://example.test/a//b///', expected: 'https://example.test/a//b' },
    { name: 'an encoded slash', input: 'https://example.test/a%2F/', expected: 'https://example.test/a%2F' },
    { name: 'a Unicode context path', input: 'https://example.test/ä/東京/🙂///', expected: 'https://example.test/ä/東京/🙂' },
    { name: 'a context path without trailing slashes', input: 'https://example.test/prezius-register', expected: 'https://example.test/prezius-register' },
  ])('should remove only trailing slashes for $name', ({ input, expected }) => {
    expect(removeTrailingSlashes(input)).toBe(expected);
  });

  it('should remove a long trailing slash run completely', () => {
    const input = 'https://example.test/prezius-application' + '/'.repeat(100_000);

    expect(removeTrailingSlashes(input)).toBe('https://example.test/prezius-application');
  });

  it('should preserve a long internal slash run followed by a non-slash', () => {
    const input = 'https://example.test/' + '/'.repeat(100_000) + 'context';

    expect(removeTrailingSlashes(input)).toBe(input);
  });
});
