#include <stdio.h>

int n;

char grade(int k)
{
    if(k>=90)
    {
        return 'A';
    }
    
    else
    {
        return 'F';
    }
}
int main()
{
  scanf("%d", &n);
  printf("%c", grade(n));
  return 0;
}