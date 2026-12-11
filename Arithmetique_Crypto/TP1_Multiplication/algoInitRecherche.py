def reduire(c,n,p,delta):
    #c c est une liste exemple 1024 = [4,2,0,1]
    q0 = c[n:]
    r0 = c[:n]
    i = 0
    r = r0
    temp = []
    while(q0 > 0):
        temp = mult(q0,delta)


def mult(q, delta):
    # q = [x,x,x,x]
    # delta = [x]
    d = delta[0]
    resultat = []
    ret = 0
    for chiffre in q:
        temp = chiffre * d + ret
        ret = 0
        while temp > 9:
            ret += 1
            temp = temp - 10
        resultat.append(temp)
    if ret > 0:
        resultat.append(ret)
    return resultat
